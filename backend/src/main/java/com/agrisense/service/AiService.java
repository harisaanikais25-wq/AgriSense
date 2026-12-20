package com.agrisense.service;
import com.agrisense.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class AiService {
    private final DecisionService decisions;private final AiProvider provider;private final ObjectMapper mapper;
    public AiService(DecisionService decisions,AiProvider provider,ObjectMapper mapper){this.decisions=decisions;this.provider=provider;this.mapper=mapper;}
    public record Response(String status,AiProvider.Answer answer,IrrigationEngine.Recommendation authoritativeRecommendation,List<String> contextUsed){}
    public Response ask(User u,Plot p,String question){
        var d=decisions.dashboard(u,p);var r=d.recommendation();
        var context=new LinkedHashMap<String,Object>();
        context.put("plot",d.summary().plot());context.put("crop",d.summary().crop());context.put("cropCycle",d.summary().cycle());context.put("soilProfile",d.summary().soilProfile());
        context.put("latestSoilAndTrend",d.readings().stream().limit(14).toList());
        context.put("weather",d.weather());context.put("irrigationHistory",d.irrigationEvents().stream().limit(10).toList());
        context.put("authoritativeRecommendation",r);context.put("advisories",d.advisories().stream().limit(5).toList());
        List<String> used=new ArrayList<>(context.keySet());
        try{var answer=provider.answer(question,mapper.writeValueAsString(context));return new Response("AI",answer,r,used);}
        catch(InterruptedException ex){Thread.currentThread().interrupt();return fallback(r,used);}
        catch(Exception ex){return fallback(r,used);}
    }
    private Response fallback(IrrigationEngine.Recommendation r,List<String> used){
        return new Response("FALLBACK",new AiProvider.Answer("The AI assistant is unavailable or not configured. The rule-based recommendation is "+r.action()+".",r.reasons(),List.of("No AI response was generated.",r.caveat())),r,used);
    }
}
