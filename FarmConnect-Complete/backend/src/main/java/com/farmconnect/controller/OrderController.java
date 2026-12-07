package com.farmconnect.controller;

import com.farmconnect.dto.OrderDtos.*;
import com.farmconnect.entity.OrderStatus;
import com.farmconnect.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service){this.service=service;}
    @PostMapping public OrderResponse create(Authentication a,@Valid @RequestBody CreateOrderRequest r){return service.create(a.getName(),r);}
    @GetMapping("/my") public List<OrderResponse> mine(Authentication a){return service.mine(a.getName());}
    @GetMapping("/incoming") public List<OrderResponse> incoming(Authentication a){return service.mine(a.getName()).stream().filter(o->o.farmerId()!=null).toList();}
    @PatchMapping("/{id}/status") public OrderResponse status(Authentication a,@PathVariable Long id,@Valid @RequestBody StatusRequest r){return service.updateStatus(a.getName(),id,r.status());}
}