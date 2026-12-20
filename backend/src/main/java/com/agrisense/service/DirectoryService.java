package com.agrisense.service;
import com.agrisense.model.*;
import com.agrisense.repository.*;
import com.agrisense.web.ApiException;
import com.agrisense.web.Requests.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class DirectoryService {
    private final DemoAccess access;private final UserRepository users;private final FarmerRepository farmers;private final FarmRepository farms;private final FpoRepository fpos;private final CropRepository crops;private final KcReferenceRepository kc;private final NotificationRepository notifications;
    public DirectoryService(DemoAccess access,UserRepository users,FarmerRepository farmers,FarmRepository farms,FpoRepository fpos,CropRepository crops,KcReferenceRepository kc,NotificationRepository notifications){
        this.access=access;this.users=users;this.farmers=farmers;this.farms=farms;this.fpos=fpos;this.crops=crops;this.kc=kc;this.notifications=notifications;
    }
    public void coordinator(User u){if(!"FPO".equals(u.role))throw ApiException.forbidden();}
    @Transactional public Farmer farmer(User u,Long id,FarmerInput in){
        coordinator(u);Farmer f=id==null?new Farmer():access.farmer(u,id);User account=id==null?new User():access.user(f.userId);
        account.name=in.name().trim();account.email=in.email().trim();account.role="FARMER";account.fpoId=u.fpoId;account=users.save(account);
        f.userId=account.id;f.fpoId=u.fpoId;f.name=in.name().trim();f.location=in.location().trim();return farmers.save(f);
    }
    @Transactional public void deleteFarmer(User u,Long id){
        coordinator(u);Farmer f=access.farmer(u,id);
        if(!farms.findByFarmerId(id).isEmpty())throw ApiException.bad("Delete or transfer this farmer's farms before removing the account.");
        notifications.deleteAll(notifications.findByUserIdOrderByCreatedAtDesc(f.userId));
        farmers.delete(f);farmers.flush();users.deleteById(f.userId);
    }
    @Transactional public User updateUser(User actor,Long id,UserInput in){
        User account=access.user(id);if(!actor.id.equals(id)&&(!"FPO".equals(actor.role)||!actor.fpoId.equals(account.fpoId)))throw ApiException.forbidden();
        account.name=in.name().trim();account.email=in.email().trim();users.save(account);
        farmers.findByUserId(id).ifPresent(f->{f.name=account.name;farmers.save(f);});return account;
    }
    @Transactional public Fpo organisation(User actor,Long id,OrganisationInput in){
        coordinator(actor);if(id!=null&&!actor.fpoId.equals(id))throw ApiException.forbidden();
        Fpo f=id==null?new Fpo():fpos.findById(id).orElseThrow(()->ApiException.notFound("Organisation not found."));
        f.name=in.name().trim();f.location=in.location().trim();f=fpos.save(f);
        User account=id==null?new User():actor;account.name=in.coordinatorName().trim();account.email=in.coordinatorEmail().trim();account.role="FPO";account.fpoId=f.id;users.save(account);return f;
    }
    @Transactional public void deleteOrganisation(User actor,Long id){
        coordinator(actor);if(!actor.fpoId.equals(id))throw ApiException.forbidden();
        if(!farmers.findByFpoId(id).isEmpty())throw ApiException.bad("Remove all farmers before deleting this demo organisation.");
        for(User u:users.findByFpoId(id)){notifications.deleteAll(notifications.findByUserIdOrderByCreatedAtDesc(u.id));users.delete(u);}
        users.flush();fpos.deleteById(id);
    }
    public Crop crop(User u,Long id,CropInput in){coordinator(u);Crop c=id==null?new Crop():crops.findById(id).orElseThrow(()->ApiException.notFound("Crop not found."));c.name=in.name().trim();return crops.save(c);}
    public void deleteCrop(User u,Long id){coordinator(u);crops.deleteById(id);}
    public KcReference coefficient(User u,Long id,KcInput in){coordinator(u);crops.findById(in.cropId()).orElseThrow(()->ApiException.bad("Unknown crop."));KcReference k=id==null?new KcReference():kc.findById(id).orElseThrow(()->ApiException.notFound("Coefficient not found."));k.cropId=in.cropId();k.stage=in.stage();k.coefficient=in.coefficient();k.source=in.source().trim();return kc.save(k);}
    public void deleteCoefficient(User u,Long id){coordinator(u);kc.deleteById(id);}
}
