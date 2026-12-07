package com.farmconnect.controller;

import com.farmconnect.dto.AuthDtos.*;
import com.farmconnect.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service){this.service=service;}
    @PostMapping("/register") public AuthResponse register(@Valid @RequestBody RegisterRequest r){return service.register(r);}
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest r){return service.login(r);}
    @GetMapping("/me") public String me(org.springframework.security.core.Authentication a){return a.getName();}
    @PostMapping("/logout") public java.util.Map<String,String> logout(){return java.util.Map.of("message","Remove the JWT from the client to log out.");}
}