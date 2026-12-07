package com.farmconnect.controller;

import com.farmconnect.dto.CropDtos.*;
import com.farmconnect.service.CropService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/crops")
public class CropController {
    private final CropService service;
    public CropController(CropService service){this.service=service;}
    @GetMapping public List<CropResponse> browse(@RequestParam(required=false) String search,@RequestParam(required=false) String quality){return service.browse(search,quality);}
    @GetMapping("/my") public List<CropResponse> mine(Authentication a){return service.mine(a.getName());}
    @PostMapping public CropResponse create(Authentication a,@Valid @RequestBody CropRequest r){return service.create(a.getName(),r);}
    @PutMapping("/{id}") public CropResponse update(Authentication a,@PathVariable Long id,@Valid @RequestBody CropRequest r){return service.update(a.getName(),id,r);}
    @DeleteMapping("/{id}") public void delete(Authentication a,@PathVariable Long id){service.delete(a.getName(),id);}
}