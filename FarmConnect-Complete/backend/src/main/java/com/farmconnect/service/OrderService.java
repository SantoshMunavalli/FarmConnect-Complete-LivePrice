package com.farmconnect.service;

import com.farmconnect.dto.OrderDtos.*;
import com.farmconnect.entity.*;
import com.farmconnect.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orders; private final CropService cropService;
    public OrderService(OrderRepository orders,CropService cropService){this.orders=orders;this.cropService=cropService;}
    @Transactional
    public OrderResponse create(String mobile,CreateOrderRequest r){
        User buyer=cropService.user(mobile);
        if(buyer.getRole()!=Role.BUYER) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only buyers can place orders");
        CropListing crop=cropService.getEntityForUpdate(r.cropId());
        if(!crop.isAvailable()||crop.getQuantityKg().compareTo(r.quantityKg())<0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Crop is unavailable or requested quantity exceeds stock");
        crop.reduceQuantity(r.quantityKg());
        return dto(orders.save(new CropOrder(buyer,crop,r.quantityKg())));
    }
    @Transactional(readOnly=true)
    public List<OrderResponse> mine(String mobile){
        User u=cropService.user(mobile);
        if(u.getRole()==Role.BUYER) return orders.findByBuyerIdOrderByCreatedAtDesc(u.getId()).stream().map(this::dto).toList();
        if(u.getRole()==Role.FARMER) return orders.findByFarmerIdOrderByCreatedAtDesc(u.getId()).stream().map(this::dto).toList();
        return List.of();
    }
    @Transactional
    public OrderResponse updateStatus(String mobile,Long id,OrderStatus next){
        User u=cropService.user(mobile);
        CropOrder o=orders.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
        if(u.getRole()==Role.FARMER && o.getFarmer().getId().equals(u.getId())) {
            if(o.getStatus()==OrderStatus.PENDING && (next==OrderStatus.ACCEPTED || next==OrderStatus.REJECTED)) {
                if(next==OrderStatus.REJECTED) o.getCrop().restoreQuantity(o.getQuantityKg());
                o.setStatus(next); return dto(o);
            }
            if(o.getStatus()==OrderStatus.ACCEPTED && next==OrderStatus.DELIVERED) {
                o.setStatus(next); return dto(o);
            }
        }
        if(o.getStatus()==OrderStatus.PENDING && u.getRole()==Role.BUYER &&
           o.getBuyer().getId().equals(u.getId()) && next==OrderStatus.CANCELLED) {
            o.getCrop().restoreQuantity(o.getQuantityKg());
            o.setStatus(next); return dto(o);
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You cannot change this order status");
    }
    private OrderResponse dto(CropOrder o){return new OrderResponse(o.getId(),o.getBuyer().getId(),o.getBuyer().getFullName(),
      o.getFarmer().getId(),o.getFarmer().getFullName(),o.getCrop().getId(),o.getCrop().getCropName(),
      o.getQuantityKg(),o.getPricePerKg(),o.getTotalAmount(),o.getStatus(),o.getCreatedAt());}
}