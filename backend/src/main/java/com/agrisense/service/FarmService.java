package com.agrisense.service;
import com.agrisense.model.*;
import com.agrisense.repository.*;
import com.agrisense.web.ApiException;
import com.agrisense.web.Requests.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
@Service
public class FarmService {
    public final DemoAccess access; public final FarmRepository farms; public final PlotRepository plots; public final CropRepository crops;
    public final CropCycleRepository cycles; public final SoilProfileRepository profiles; public final SensorReadingRepository readings;
    public FarmService(DemoAccess access,FarmRepository farms,PlotRepository plots,CropRepository crops,CropCycleRepository cycles,SoilProfileRepository profiles,SensorReadingRepository readings){
        this.access=access;this.farms=farms;this.plots=plots;this.crops=crops;this.cycles=cycles;this.profiles=profiles;this.readings=readings;
    }
    public List<Crop> listCrops(){return crops.findAll();}
    public List<CropCycle> listCycles(Long id){return cycles.findByPlotIdOrderByCreatedAtDesc(id);}
    public Optional<SoilProfile> findProfile(Long id){return profiles.findByPlotId(id);}
    public List<Plot> accessiblePlots(User u){return access.plots(u);}
    public record PlotSummary(Plot plot,Farm farm,Farmer farmer,CropCycle cycle,Crop crop,SoilProfile soilProfile,SensorReading latestReading){}
    public PlotSummary summary(User u,Plot p){
        Farm farm=access.farm(u,p.farmId);Farmer farmer=access.farmer(u,farm.farmerId);
        CropCycle c=cycles.findByPlotIdAndActiveTrue(p.id).orElse(null);
        return new PlotSummary(p,farm,farmer,c,c==null?null:crops.findById(c.cropId).orElse(null),profiles.findByPlotId(p.id).orElse(null),readings.findFirstByPlotIdOrderByObservedAtDesc(p.id).orElse(null));
    }
    public List<PlotSummary> summaries(User u){return access.plots(u).stream().map(p->summary(u,p)).toList();}
    public Farm saveFarm(User u,Long id,FarmInput input){
        access.farmer(u,input.farmerId());Farm f=id==null?new Farm():access.farm(u,id);
        f.farmerId=input.farmerId();f.name=input.name().trim();f.location=input.location().trim();return farms.save(f);
    }
    public void deleteFarm(User u,Long id){farms.delete(access.farm(u,id));}
    @Transactional public PlotSummary savePlot(User u,Long id,PlotInput input){
        access.farm(u,input.farmId());crops.findById(input.cropId()).orElseThrow(()->ApiException.bad("Unknown crop."));
        Plot p=id==null?new Plot():access.plot(u,id);
        p.farmId=input.farmId();p.name=input.name().trim();p.location=input.location().trim();p.areaHectares=input.areaHectares();p.latitude=input.latitude();p.longitude=input.longitude();p.soilType=input.soilType();p.irrigationMethod=input.irrigationMethod();
        p=plots.save(p);
        CropCycle c=cycles.findByPlotIdAndActiveTrue(p.id).orElseGet(CropCycle::new);
        c.plotId=p.id;c.cropId=input.cropId();c.stage=input.stage();c.plantedOn=input.plantedOn();c.active=true;cycles.save(c);
        return summary(u,p);
    }
    public void deletePlot(User u,Long id){plots.delete(access.plot(u,id));}
    @Transactional public CropCycle newCycle(User u,Long id,CycleInput input){
        access.plot(u,id);crops.findById(input.cropId()).orElseThrow(()->ApiException.bad("Unknown crop."));
        cycles.findByPlotIdAndActiveTrue(id).ifPresent(c->{c.active=false;cycles.saveAndFlush(c);});
        CropCycle c=new CropCycle();c.plotId=id;c.cropId=input.cropId();c.stage=input.stage();c.plantedOn=input.plantedOn();c.active=true;return cycles.save(c);
    }
    public SoilProfile saveProfile(User u,Long id,ProfileInput in){
        access.plot(u,id);if(in.lowerMoisture()>=in.upperMoisture())throw ApiException.bad("Lower moisture must be less than upper moisture.");
        SoilProfile s=profiles.findByPlotId(id).orElseGet(SoilProfile::new);s.plotId=id;s.lowerMoisture=in.lowerMoisture();s.upperMoisture=in.upperMoisture();return profiles.save(s);
    }
    public SensorReading saveReading(User u,Long id,ReadingInput in){
        access.plot(u,id);SensorReading r=new SensorReading();r.plotId=id;r.moisture=in.moisture();r.temperature=in.temperature();r.ph=in.ph();r.source=in.source();r.observedAt=in.observedAt()==null?Instant.now():in.observedAt();return readings.save(r);
    }
    public SensorReading generateReading(User u,Long id){
        var rng=new Random(); return saveReading(u,id,new ReadingInput(Math.round((15+rng.nextDouble()*24)*10)/10.0,Math.round((23+rng.nextDouble()*10)*10)/10.0,Math.round((6+rng.nextDouble()*1.5)*10)/10.0,"SIMULATED",Instant.now()));
    }
    public List<SensorReading> readings(User u,Long id,Instant from,Instant to){
        access.plot(u,id);if(from!=null&&to!=null&&from.isAfter(to))throw ApiException.bad("Start date must be before end date.");
        return readings.findByPlotIdOrderByObservedAtDesc(id).stream().filter(r->(from==null||!r.observedAt.isBefore(from))&&(to==null||!r.observedAt.isAfter(to))).toList();
    }
}
