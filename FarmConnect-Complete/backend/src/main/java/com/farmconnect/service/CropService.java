package com.farmconnect.service;

import com.farmconnect.dto.CropDtos.*;
import com.farmconnect.entity.*;
import com.farmconnect.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class CropService {
    private final CropRepository crops; private final UserRepository users;
    public CropService(CropRepository crops,UserRepository users){this.crops=crops;this.users=users;}
    @Transactional(readOnly=true)
    public List<CropResponse> browse(String q,String quality){
        return crops.findByAvailableTrue().stream()
          .filter(c->q==null||q.isBlank()||c.getCropName().toLowerCase().contains(q.toLowerCase()))
          .filter(c->quality==null||quality.isBlank()||c.getQuality().equalsIgnoreCase(quality))
          .map(this::dto).toList();
    }
    @Transactional(readOnly=true)
    public List<CropResponse> mine(String mobile){
        User u=user(mobile); return crops.findByFarmerId(u.getId()).stream().map(this::dto).toList();
    }
    @Transactional public CropResponse create(String mobile,CropRequest r){
        User u=user(mobile); requireRole(u,Role.FARMER);
        return dto(crops.save(new CropListing(u,r.cropName().trim(),r.quantityKg(),r.quality(),r.location().trim(),r.pricePerKg())));
    }
    @Transactional public CropResponse update(String mobile,Long id,CropRequest r){
        User u=user(mobile); requireRole(u,Role.FARMER);
        CropListing c=crops.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Crop not found"));
        if(!c.getFarmer().getId().equals(u.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You can only edit your own crops");
        c.update(r.cropName().trim(),r.quantityKg(),r.quality(),r.location().trim(),r.pricePerKg()); return dto(c);
    }
    @Transactional public void delete(String mobile,Long id){
        User u=user(mobile); requireRole(u,Role.FARMER);
        CropListing c=crops.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Crop not found"));
        if(!c.getFarmer().getId().equals(u.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You can only delete your own crops");
        crops.delete(c);
    }
    public CropListing getEntity(Long id){return crops.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Crop not found"));}
    public CropListing getEntityForUpdate(Long id){return crops.findByIdForUpdate(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Crop not found"));}
    public User user(String mobile){return users.findByMobile(mobile).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));}
    private void requireRole(User u,Role role){if(u.getRole()!=role)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"This operation requires role "+role);}
    private CropResponse dto(CropListing c){return new CropResponse(c.getId(),c.getFarmer().getId(),c.getFarmer().getFullName(),c.getCropName(),c.getQuantityKg(),c.getQuality(),c.getLocation(),c.getPricePerKg(),c.isAvailable(),c.getCreatedAt());}
}