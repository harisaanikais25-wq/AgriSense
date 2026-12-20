package com.agrisense.service;
import com.agrisense.model.*;
import com.agrisense.repository.*;
import com.agrisense.web.Requests.EventInput;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
@Service
public class DecisionService {
    private final FarmService farms; private final WeatherService weather; private final IrrigationEngine engine;
    private final KcReferenceRepository kc;private final IrrigationEventRepository events;private final AdvisoryRepository advisories;private final NotificationRepository notifications;
    public DecisionService(FarmService farms,WeatherService weather,IrrigationEngine engine,KcReferenceRepository kc,IrrigationEventRepository events,AdvisoryRepository advisories,NotificationRepository notifications){
        this.farms=farms;this.weather=weather;this.engine=engine;this.kc=kc;this.events=events;this.advisories=advisories;this.notifications=notifications;
    }
    public List<IrrigationEvent> events(Plot p){return events.findByPlotIdOrderByOccurredAtDesc(p.id);}
    public IrrigationEvent log(Plot p,EventInput in){IrrigationEvent e=new IrrigationEvent();e.plotId=p.id;e.volumeLitres=in.volumeLitres();e.notes=in.notes();e.occurredAt=in.occurredAt()==null?Instant.now():in.occurredAt();return events.save(e);}
    public List<Advisory> advisories(Plot p){return advisories.findByPlotIdOrderByCreatedAtDesc(p.id).stream().sorted(Comparator.comparingInt(a->switch(a.priority){case "HIGH"->0;case "MEDIUM"->1;default->2;})).toList();}
    public List<Notification> notifications(User u){return notifications.findByUserIdOrderByCreatedAtDesc(u.id);}
    public Notification markRead(User u,Long id){Notification n=notifications.findById(id).filter(x->x.userId.equals(u.id)).orElseThrow(com.agrisense.web.ApiException::forbidden);n.read=true;return notifications.save(n);}
    private WeatherRecord on(List<WeatherRecord> r,LocalDate d){return r.stream().filter(x->x.weatherDate.equals(d)).findFirst().orElse(null);}
    public IrrigationEngine.Recommendation recommend(User u,Plot p){
        var s=farms.summary(u,p);var w=weather.history(p);var soil=s.latestReading();var profile=s.soilProfile();
        LocalDate today=LocalDate.now(WeatherService.REGION);var t=on(w.records(),today);var tomorrow=on(w.records(),today.plusDays(1));var prev1=on(w.records(),today.minusDays(1));var prev2=on(w.records(),today.minusDays(2));
        Double rain=prev1!=null&&prev2!=null&&prev1.rainfall!=null&&prev2.rainfall!=null?prev1.rainfall+prev2.rainfall:null;
        Double coeff=s.cycle()==null?null:kc.findByCropIdAndStage(s.cycle().cropId,s.cycle().stage).map(x->x.coefficient).orElse(null);
        boolean recent=events(p).stream().anyMatch(e->e.occurredAt.isAfter(Instant.now().minus(Duration.ofHours(12))));
        boolean staleWeather=t!=null&&t.fetchedAt.isBefore(Instant.now().minus(Duration.ofHours(24)));
        return engine.calculate(new IrrigationEngine.Inputs(coeff,t==null?null:t.et0,soil==null?null:soil.moisture,profile==null?null:profile.lowerMoisture,profile==null?null:profile.upperMoisture,rain,t==null?null:t.rainfall,tomorrow==null?null:tomorrow.rainfall,p.areaHectares,p.irrigationMethod,
            soil!=null&&soil.observedAt.isBefore(Instant.now().minus(Duration.ofHours(48))),staleWeather,recent,t==null?"UNAVAILABLE":t.source,soil==null?"UNAVAILABLE":soil.source));
    }
    public record Dashboard(FarmService.PlotSummary summary,WeatherService.WeatherView weather,IrrigationEngine.Recommendation recommendation,List<SensorReading> readings,List<IrrigationEvent> irrigationEvents,List<Advisory> advisories){}
    public Dashboard dashboard(User u,Plot p){return new Dashboard(farms.summary(u,p),weather.history(p),recommend(u,p),farms.readings(u,p.id,null,null),events(p),advisories(p));}
    public record PlotStatus(FarmService.PlotSummary summary,IrrigationEngine.Recommendation recommendation){}
    public List<PlotStatus> overview(User u){return farms.accessiblePlots(u).stream().map(p->new PlotStatus(farms.summary(u,p),recommend(u,p))).toList();}
    @Transactional public List<Advisory> generate(User u,Plot p){
        var r=recommend(u,p);var s=farms.summary(u,p);List<Advisory> generated=new ArrayList<>();
        generated.add(add(p,"Irrigation: "+r.action(),r.action().equals("REVIEW")?"HIGH":r.action().equals("IRRIGATE")?"MEDIUM":"LOW",String.join(" ",r.reasons()),"Deterministic inputs: "+r.inputs()));
        if(s.latestReading()!=null&&(s.latestReading().ph<5.5||s.latestReading().ph>8.0))generated.add(add(p,"Check soil pH","MEDIUM","The demo pH reading is outside a broad screening band. Verify before changing soil treatment.","Reading "+s.latestReading().id+" ("+s.latestReading().source+")"));
        for(Advisory a:generated){Notification n=new Notification();n.userId=u.id;n.plotId=p.id;n.message=p.name+": "+a.title;n.read=false;notifications.save(n);}
        return generated;
    }
    private Advisory add(Plot p,String title,String priority,String reason,String used){Advisory a=new Advisory();a.plotId=p.id;a.title=title;a.priority=priority;a.explanation=reason;a.dataUsed=used;return advisories.save(a);}
}
