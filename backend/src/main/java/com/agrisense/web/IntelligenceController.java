package com.agrisense.web;
import com.agrisense.model.*;
import com.agrisense.service.*;
import com.agrisense.web.Requests.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.*;
@RestController
@RequestMapping("/api")
public class IntelligenceController {
    private final DemoAccess access;private final WeatherService weather;private final DecisionService decisions;private final AiService ai;
    public IntelligenceController(DemoAccess access,WeatherService weather,DecisionService decisions,AiService ai){this.access=access;this.weather=weather;this.decisions=decisions;this.ai=ai;}
    private Plot plot(Long uid,Long id){return access.plot(access.user(uid),id);}
    @GetMapping("/plots/{id}/dashboard") public DecisionService.Dashboard dashboard(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){return decisions.dashboard(access.user(uid),plot(uid,id));}
    @GetMapping("/overview") public List<DecisionService.PlotStatus> overview(@RequestHeader("X-Demo-User") Long uid){return decisions.overview(access.user(uid));}
    @GetMapping("/plots/{id}/weather") public WeatherService.WeatherView weather(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){return weather.history(plot(uid,id));}
    @PostMapping("/plots/{id}/weather/refresh") public WeatherService.WeatherView refresh(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){return weather.refresh(plot(uid,id));}
    @GetMapping("/plots/{id}/recommendation") public IrrigationEngine.Recommendation recommendation(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){return decisions.recommend(access.user(uid),plot(uid,id));}
    @GetMapping("/plots/{id}/irrigation-events") public List<IrrigationEvent> events(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){return decisions.events(plot(uid,id));}
    @PostMapping("/plots/{id}/irrigation-events") @ResponseStatus(HttpStatus.CREATED) public IrrigationEvent log(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id,@Valid @RequestBody EventInput in){return decisions.log(plot(uid,id),in);}
    @GetMapping("/plots/{id}/advisories") public List<Advisory> advisories(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){return decisions.advisories(plot(uid,id));}
    @PostMapping("/plots/{id}/advisories") @ResponseStatus(HttpStatus.CREATED) public List<Advisory> generate(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){return decisions.generate(access.user(uid),plot(uid,id));}
    @GetMapping("/notifications") public List<Notification> notifications(@RequestHeader("X-Demo-User") Long uid){return decisions.notifications(access.user(uid));}
    @PutMapping("/notifications/{id}/read") public Notification markRead(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){return decisions.markRead(access.user(uid),id);}
    @PostMapping("/plots/{id}/assistant") public AiService.Response ask(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id,@Valid @RequestBody QuestionInput in){return ai.ask(access.user(uid),plot(uid,id),in.question());}
}
