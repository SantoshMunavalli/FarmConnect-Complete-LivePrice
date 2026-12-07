package com.farmconnect.exception;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> status(ResponseStatusException e){
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("timestamp",Instant.now().toString(),
          "status",e.getStatusCode().value(),"error",e.getReason()==null?"Request failed":e.getReason()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validation(MethodArgumentNotValidException e){
        String message=e.getBindingResult().getFieldErrors().stream()
          .map(x->x.getField()+": "+x.getDefaultMessage()).collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(Map.of("timestamp",Instant.now().toString(),"status",400,"error",message));
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<?> unexpected(Exception e){
        return ResponseEntity.status(500).body(Map.of("timestamp",Instant.now().toString(),"status",500,"error","Unexpected server error"));
    }
}