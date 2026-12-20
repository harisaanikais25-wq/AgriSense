package com.agrisense.service;
import org.springframework.stereotype.Component;
import java.util.*;
@Component
public class IrrigationEngine {
    public record Inputs(Double kc,Double et0,Double moisture,Double lower,Double upper,Double recentRain,Double todayRain,Double tomorrowRain,Double hectares,String method,boolean staleSoil,boolean staleWeather,boolean recentIrrigation,String weatherSource,String soilSource){}
    public record Recommendation(String action,List<String> reasons,List<String> missing,Inputs inputs,Double etcMm,Double netMm,Double grossLitres,String caveat){}
    public Recommendation calculate(Inputs i){
        List<String> missing=new ArrayList<>(),reasons=new ArrayList<>();
        if(i.kc==null)missing.add("crop stage coefficient");
        if(i.et0==null)missing.add("today's ET0");
        if(i.moisture==null)missing.add("latest soil moisture");
        if(i.lower==null||i.upper==null)missing.add("soil moisture thresholds");
        if(i.recentRain==null)missing.add("rainfall for previous two days");
        if(i.todayRain==null)missing.add("today's rainfall forecast");
        if(i.tomorrowRain==null)missing.add("tomorrow's rainfall forecast");
        if(i.hectares==null||i.hectares<=0)missing.add("plot area");
        Double efficiency=switch(i.method==null?"":i.method){case "DRIP"->0.90;case "SPRINKLER"->0.75;case "FLOOD"->0.60;default->null;};
        if(efficiency==null)missing.add("irrigation method");
        Double etc=i.kc!=null&&i.et0!=null?i.kc*i.et0:null;
        Double net=etc!=null&&i.todayRain!=null?Math.max(0,etc-0.8*i.todayRain):null;
        Double litres=net!=null&&efficiency!=null&&i.hectares!=null?net*i.hectares*10000/efficiency:null;
        if(etc!=null)reasons.add(String.format(Locale.ROOT,"ETc = %.2f × %.2f = %.2f mm/day.",i.kc,i.et0,etc));
        if(net!=null)reasons.add(String.format(Locale.ROOT,"Illustrative daily net depth: %.2f mm after 80%% of today's forecast rain.",net));
        if(efficiency!=null)reasons.add("Assumed application efficiency: "+Math.round(efficiency*100)+"% for "+i.method.toLowerCase()+".");
        String action;
        if(!missing.isEmpty()||i.staleSoil||i.staleWeather){action="REVIEW";if(!missing.isEmpty())reasons.add("Missing: "+String.join(", ",missing)+".");if(i.staleSoil)reasons.add("Latest soil reading is older than 48 hours.");if(i.staleWeather)reasons.add("Weather is older than 24 hours; refresh it.");}
        else if(i.moisture>=i.upper){action="WAIT";reasons.add("Moisture is at or above the upper demo threshold.");}
        else if(i.moisture<i.lower&&i.recentIrrigation){action="REVIEW";reasons.add("Low moisture after a recent irrigation event; inspect the plot before adding water.");}
        else if(i.moisture<i.lower&&i.recentRain>=15){action="REVIEW";reasons.add("Low moisture despite substantial recent modeled rain; verify infiltration and the soil reading.");}
        else if(net<=0||i.tomorrowRain>=8){action="WAIT";reasons.add("Today's forecast may cover daily demand or substantial rain is forecast tomorrow; reassess after rain.");}
        else if(i.moisture<i.lower){action="IRRIGATE";reasons.add("Moisture is below the demo threshold and today's modeled water demand remains positive.");}
        else{action="WAIT";reasons.add("Moisture is within the configured demo range; monitor the next reading.");}
        if(i.recentRain!=null)reasons.add(String.format(Locale.ROOT,"Previous two days' modeled rainfall: %.1f mm (context, not subtracted again).",i.recentRain));
        return new Recommendation(action,reasons,missing,i,round(etc),round(net),round(litres),"Educational prototype. Soil inputs are simulated/user-entered; weather may be demo or model data. Daily gross demand is illustrative, not a field-validated irrigation dose. Verify in the field.");
    }
    private Double round(Double v){return v==null?null:Math.round(v*100)/100.0;}
}
