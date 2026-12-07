package com.farmconnect.service;

import com.farmconnect.dto.AuthDtos.*;
import com.farmconnect.entity.User;
import com.farmconnect.repository.UserRepository;
import com.farmconnect.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder; private final JwtTokenProvider tokens;
    public AuthService(UserRepository users,PasswordEncoder encoder,JwtTokenProvider tokens){
        this.users=users;this.encoder=encoder;this.tokens=tokens;
    }
    @Transactional
    public AuthResponse register(RegisterRequest r){
        if(users.existsByMobile(r.mobile())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Mobile number already registered");
        User u=users.save(new User(r.fullName().trim(),r.mobile(),encoder.encode(r.password()),r.role()));
        return response(u);
    }
    public AuthResponse login(LoginRequest r){
        User u=users.findByMobile(r.mobile()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid mobile number or password"));
        if(!encoder.matches(r.password(),u.getPasswordHash())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid mobile number or password");
        return response(u);
    }
    private AuthResponse response(User u){return new AuthResponse(tokens.createToken(u),u.getId(),u.getFullName(),u.getMobile(),u.getRole());}
}