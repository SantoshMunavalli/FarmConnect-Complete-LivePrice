package com.farmconnect.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.net.http.HttpClient;
import java.util.Map;

@RestController @RequestMapping("/api/predictions")
public class PredictionController {
    private final RestClient client;
    public PredictionController(@Value("${app.ai.base-url:http://localhost:8000}") String baseUrl){
        HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        this.client = RestClient.builder()
          .baseUrl(baseUrl)
          .requestFactory(new JdkClientHttpRequestFactory(http))
          .build();
    }
    @GetMapping("/crops") public Object crops(){
        return client.get().uri("/crops").retrieve().body(Object.class);
    }
    @PostMapping public ResponseEntity<Object> predict(@RequestBody Map<String,Object> request){
        Object result=client.post().uri("/predict").contentType(MediaType.APPLICATION_JSON)
          .body(request).retrieve().body(Object.class);
        return ResponseEntity.ok(result);
    }
}