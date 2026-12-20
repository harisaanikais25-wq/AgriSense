package com.agrisense.service;
import com.agrisense.model.*;
import com.agrisense.repository.*;
import com.agrisense.web.ApiException;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class DemoAccess {
    private final UserRepository users; private final FarmerRepository farmers; private final FarmRepository farms; private final PlotRepository plots;
    public DemoAccess(UserRepository users,FarmerRepository farmers,FarmRepository farms,PlotRepository plots){this.users=users;this.farmers=farmers;this.farms=farms;this.plots=plots;}
    public User user(Long id){return users.findById(id).orElseThrow(()->ApiException.notFound("Demo user not found."));}
    public List<Farmer> farmers(User u){return u.role.equals("FPO")?farmers.findByFpoId(u.fpoId):farmers.findByUserId(u.id).stream().toList();}
    public Farmer farmer(User u,Long id){return farmers(u).stream().filter(f->f.id.equals(id)).findFirst().orElseThrow(ApiException::forbidden);}
    public List<Farm> farms(User u){return farms.findByFarmerIdIn(farmers(u).stream().map(f->f.id).toList());}
    public Farm farm(User u,Long id){return farms(u).stream().filter(f->f.id.equals(id)).findFirst().orElseThrow(ApiException::forbidden);}
    public List<Plot> plots(User u){return plots.findByFarmIdIn(farms(u).stream().map(f->f.id).toList());}
    public Plot plot(User u,Long id){Plot p=plots.findById(id).orElseThrow(()->ApiException.notFound("Plot not found."));farm(u,p.farmId);return p;}
}
