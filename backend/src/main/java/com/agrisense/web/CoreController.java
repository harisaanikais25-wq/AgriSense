package com.agrisense.web;
import com.agrisense.model.*;
import com.agrisense.repository.*;
import com.agrisense.service.*;
import com.agrisense.web.Requests.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;
@RestController
@RequestMapping("/api")
public class CoreController {
    private final FarmService service;private final DemoAccess access;private final UserRepository users;private final FpoRepository fpos;private final KcReferenceRepository kc;
    public CoreController(FarmService service,DemoAccess access,UserRepository users,FpoRepository fpos,KcReferenceRepository kc){this.service=service;this.access=access;this.users=users;this.fpos=fpos;this.kc=kc;}
    @GetMapping("/health") public Map<String,String> health(){return Map.of("status","UP","scope","software-only prototype");}
    @GetMapping("/demo-users") public List<User> demoUsers(){return users.findAll();}
    @GetMapping("/users/me") public User me(@RequestHeader("X-Demo-User") Long uid){return access.user(uid);}
    @GetMapping("/users") public List<User> users(@RequestHeader("X-Demo-User") Long uid){User u=access.user(uid);return u.role.equals("FPO")?users.findByFpoId(u.fpoId):List.of(u);}
    @GetMapping("/fpos") public List<Fpo> fpos(@RequestHeader("X-Demo-User") Long uid){return fpos.findById(access.user(uid).fpoId).stream().toList();}
    @GetMapping("/farmers") public List<Farmer> farmers(@RequestHeader("X-Demo-User") Long uid){return access.farmers(access.user(uid));}
    @GetMapping("/farms") public List<Farm> farms(@RequestHeader("X-Demo-User") Long uid){return access.farms(access.user(uid));}
    @PostMapping("/farms") @ResponseStatus(HttpStatus.CREATED) public Farm farm(@RequestHeader("X-Demo-User") Long uid,@Valid @RequestBody FarmInput in){return service.saveFarm(access.user(uid),null,in);}
    @PutMapping("/farms/{id}") public Farm editFarm(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id,@Valid @RequestBody FarmInput in){return service.saveFarm(access.user(uid),id,in);}
    @DeleteMapping("/farms/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteFarm(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){service.deleteFarm(access.user(uid),id);}
    @GetMapping("/plots") public List<FarmService.PlotSummary> plots(@RequestHeader("X-Demo-User") Long uid){return service.summaries(access.user(uid));}
    @GetMapping("/plots/{id}") public FarmService.PlotSummary plot(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){User u=access.user(uid);return service.summary(u,access.plot(u,id));}
    @PostMapping("/plots") @ResponseStatus(HttpStatus.CREATED) public FarmService.PlotSummary createPlot(@RequestHeader("X-Demo-User") Long uid,@Valid @RequestBody PlotInput in){return service.savePlot(access.user(uid),null,in);}
    @PutMapping("/plots/{id}") public FarmService.PlotSummary editPlot(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id,@Valid @RequestBody PlotInput in){return service.savePlot(access.user(uid),id,in);}
    @DeleteMapping("/plots/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deletePlot(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){service.deletePlot(access.user(uid),id);}
    @GetMapping("/crops") public List<Crop> crops(){return service.listCrops();}
    @GetMapping("/kc-references") public List<KcReference> kc(){return kc.findAll();}
    @GetMapping("/plots/{id}/crop-cycles") public List<CropCycle> cycles(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){access.plot(access.user(uid),id);return service.listCycles(id);}
    @PostMapping("/plots/{id}/crop-cycles") @ResponseStatus(HttpStatus.CREATED) public CropCycle cycle(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id,@Valid @RequestBody CycleInput in){return service.newCycle(access.user(uid),id,in);}
    @GetMapping("/plots/{id}/soil-profile") public SoilProfile profile(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){access.plot(access.user(uid),id);return service.findProfile(id).orElseThrow(()->ApiException.notFound("No soil profile. Set demo thresholds."));}
    @PutMapping("/plots/{id}/soil-profile") public SoilProfile setProfile(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id,@Valid @RequestBody ProfileInput in){return service.saveProfile(access.user(uid),id,in);}
    @GetMapping("/plots/{id}/readings") public List<SensorReading> readings(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id,@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to){return service.readings(access.user(uid),id,from,to);}
    @PostMapping("/plots/{id}/readings") @ResponseStatus(HttpStatus.CREATED) public SensorReading reading(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id,@Valid @RequestBody ReadingInput in){return service.saveReading(access.user(uid),id,in);}
    @PostMapping("/plots/{id}/readings/simulate") @ResponseStatus(HttpStatus.CREATED) public SensorReading simulate(@RequestHeader("X-Demo-User") Long uid,@PathVariable Long id){return service.generateReading(access.user(uid),id);}
}
