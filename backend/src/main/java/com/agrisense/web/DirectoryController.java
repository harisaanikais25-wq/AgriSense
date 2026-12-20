package com.agrisense.web;
import com.agrisense.model.*;
import com.agrisense.service.*;
import com.agrisense.web.Requests.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
@RequestMapping("/api")
public class DirectoryController {
    private final DirectoryService directories; private final DemoAccess access;
    public DirectoryController(DirectoryService directories,DemoAccess access){this.directories=directories;this.access=access;}
    @PostMapping("/farmers") @ResponseStatus(HttpStatus.CREATED) public Farmer createFarmer(@RequestHeader("X-Demo-User")Long uid,@Valid @RequestBody FarmerInput in){return directories.farmer(access.user(uid),null,in);}
    @PutMapping("/farmers/{id}") public Farmer editFarmer(@RequestHeader("X-Demo-User")Long uid,@PathVariable Long id,@Valid @RequestBody FarmerInput in){return directories.farmer(access.user(uid),id,in);}
    @DeleteMapping("/farmers/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteFarmer(@RequestHeader("X-Demo-User")Long uid,@PathVariable Long id){directories.deleteFarmer(access.user(uid),id);}
    @PutMapping("/users/{id}") public User editUser(@RequestHeader("X-Demo-User")Long uid,@PathVariable Long id,@Valid @RequestBody UserInput in){return directories.updateUser(access.user(uid),id,in);}
    @PostMapping("/fpos") @ResponseStatus(HttpStatus.CREATED) public Fpo createOrg(@RequestHeader("X-Demo-User")Long uid,@Valid @RequestBody OrganisationInput in){return directories.organisation(access.user(uid),null,in);}
    @PutMapping("/fpos/{id}") public Fpo editOrg(@RequestHeader("X-Demo-User")Long uid,@PathVariable Long id,@Valid @RequestBody OrganisationInput in){return directories.organisation(access.user(uid),id,in);}
    @DeleteMapping("/fpos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteOrg(@RequestHeader("X-Demo-User")Long uid,@PathVariable Long id){directories.deleteOrganisation(access.user(uid),id);}
    @PostMapping("/crops") @ResponseStatus(HttpStatus.CREATED) public Crop createCrop(@RequestHeader("X-Demo-User")Long uid,@Valid @RequestBody CropInput in){return directories.crop(access.user(uid),null,in);}
    @PutMapping("/crops/{id}") public Crop editCrop(@RequestHeader("X-Demo-User")Long uid,@PathVariable Long id,@Valid @RequestBody CropInput in){return directories.crop(access.user(uid),id,in);}
    @DeleteMapping("/crops/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteCrop(@RequestHeader("X-Demo-User")Long uid,@PathVariable Long id){directories.deleteCrop(access.user(uid),id);}
    @PostMapping("/kc-references") @ResponseStatus(HttpStatus.CREATED) public KcReference createKc(@RequestHeader("X-Demo-User")Long uid,@Valid @RequestBody KcInput in){return directories.coefficient(access.user(uid),null,in);}
    @PutMapping("/kc-references/{id}") public KcReference editKc(@RequestHeader("X-Demo-User")Long uid,@PathVariable Long id,@Valid @RequestBody KcInput in){return directories.coefficient(access.user(uid),id,in);}
    @DeleteMapping("/kc-references/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteKc(@RequestHeader("X-Demo-User")Long uid,@PathVariable Long id){directories.deleteCoefficient(access.user(uid),id);}
}
