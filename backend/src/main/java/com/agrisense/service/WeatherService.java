package com.agrisense.service;
import com.agrisense.model.*;
import com.agrisense.repository.WeatherRecordRepository;
import com.agrisense.web.ApiException;
import com.fasterxml.jackson.databind.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.*;
@Service
public class WeatherService {
    public static final ZoneId REGION=ZoneId.of("Asia/Kolkata");
    private final WeatherRecordRepository records;
    private final ObjectMapper mapper;
    private final TransactionTemplate transactions;
    private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    @Value("${app.weather-url}") String url;
    public WeatherService(WeatherRecordRepository records,ObjectMapper mapper,TransactionTemplate transactions){
        this.records=records;this.mapper=mapper;this.transactions=transactions;
    }
    public record WeatherView(String status,String message,Instant lastSuccessfulUpdate,List<WeatherRecord> records){}
    public WeatherView history(Plot p){
        List<WeatherRecord> all=records.findByPlotIdOrderByWeatherDateAsc(p.id);
        List<WeatherRecord> live=all.stream().filter(r->"OPEN_METEO".equals(r.source)).toList();
        Instant last=live.stream().map(r->r.fetchedAt).max(Comparator.naturalOrder()).orElse(null);
        if(last!=null)return new WeatherView(last.isBefore(Instant.now().minus(Duration.ofHours(24)))?"STALE":"LIVE", "Open-Meteo model data; not on-farm measurements.",last,live);
        List<WeatherRecord> demo=all.stream().filter(r->"DEMO".equals(r.source)).toList();
        return new WeatherView(demo.isEmpty()?"UNAVAILABLE":"DEMO",demo.isEmpty()?"No weather data. Refresh to request Open-Meteo.":"Illustrative sample weather; refresh to request Open-Meteo.",null,demo);
    }
    private Double number(JsonNode a,int i){JsonNode n=a.path(i);return n.isNumber()&&Double.isFinite(n.asDouble())?n.asDouble():null;}
    private Double number(JsonNode n){return n.isNumber()&&Double.isFinite(n.asDouble())?n.asDouble():null;}
    public WeatherView refresh(Plot p){
        if(p.latitude==null||p.longitude==null||Math.abs(p.latitude)>90||Math.abs(p.longitude)>180)
            throw ApiException.bad("Valid plot coordinates are required.");
        try{
            String endpoint=url+"?latitude="+p.latitude+"&longitude="+p.longitude+
                "&current=temperature_2m,precipitation&daily=temperature_2m_max,precipitation_sum,et0_fao_evapotranspiration&past_days=2&forecast_days=5&timezone=Asia%2FKolkata";
            HttpResponse<String> response=client.send(HttpRequest.newBuilder(URI.create(endpoint)).timeout(Duration.ofSeconds(12)).GET().build(),HttpResponse.BodyHandlers.ofString());
            if(response.statusCode()!=200)throw new IllegalStateException("provider status");
            JsonNode body=mapper.readTree(response.body()),daily=body.path("daily"),dates=daily.path("time"),current=body.path("current");
            if(!dates.isArray()||dates.isEmpty())throw new IllegalStateException("missing forecast");
            Instant now=Instant.now();List<WeatherRecord> incoming=new ArrayList<>();
            for(int i=0;i<dates.size();i++){
                LocalDate date=LocalDate.parse(dates.get(i).asText());
                WeatherRecord r=new WeatherRecord();r.plotId=p.id;r.weatherDate=date;r.fetchedAt=now;r.source="OPEN_METEO";
                r.temperature=number(daily.path("temperature_2m_max"),i);r.rainfall=number(daily.path("precipitation_sum"),i);r.et0=number(daily.path("et0_fao_evapotranspiration"),i);
                if(date.equals(LocalDate.now(REGION))){r.currentTemperature=number(current.path("temperature_2m"));r.currentPrecipitation=number(current.path("precipitation"));}
                if((r.rainfall!=null&&r.rainfall<0)||(r.et0!=null&&r.et0<0))throw new IllegalStateException("invalid weather values");
                incoming.add(r);
            }
            transactions.executeWithoutResult(status->{
                for(WeatherRecord r:incoming){records.findByPlotIdAndWeatherDateAndSource(p.id,r.weatherDate,r.source).ifPresent(old->{r.id=old.id;r.createdAt=old.createdAt;});records.save(r);}
            });
            return history(p);
        }catch(InterruptedException e){Thread.currentThread().interrupt();return unavailable(p);}
        catch(Exception e){return unavailable(p);}
    }
    private WeatherView unavailable(Plot p){
        WeatherView cached=history(p);
        return new WeatherView(cached.status().equals("LIVE")?"CACHED":cached.status(),
            "Weather refresh failed. "+cached.message()+" Try again later.",cached.lastSuccessfulUpdate(),cached.records());
    }
}
