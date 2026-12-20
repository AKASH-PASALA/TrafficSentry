package com.devhub.myapp.trafficsentry.controller;
import com.devhub.myapp.trafficsentry.model.StatusResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import com.devhub.myapp.trafficsentry.service.RedisService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
public class TrafficController {
    private final RedisService redisService;
    public TrafficController(RedisService redisService) {
        this.redisService = redisService;
    }
            @GetMapping("/api/status")
            public ResponseEntity<StatusResponse>  getStatus(){
                StatusResponse statusResponse = new StatusResponse(
                    "Trafficsentry",
                    "running",
                    "Traffic sentry is ready to protect your API"
                );
                return ResponseEntity.ok(statusResponse);
            }
            @GetMapping("/api/health")
            public ResponseEntity<StatusResponse> getHealth(){
                StatusResponse statusResponse = new StatusResponse(
                    "Trafficsentry",
                    "running",
                    "Traffic sentry is healthy"
                );
                return ResponseEntity.ok(statusResponse);
            }
            @PostMapping("/api/redis/{key}/{value}")
            public ResponseEntity<Void> setRedisValue(@PathVariable  String key, @PathVariable String value) {
                redisService.setValue(key, value);
                return ResponseEntity.ok().build();
            }
            @GetMapping("/api/redis/{key}") 
            public ResponseEntity<String> getRedisValue(@PathVariable String key) {
                String value = redisService.getValue(key);
                if (value != null) {
                    return ResponseEntity.ok(value);
                } else {
                    return ResponseEntity.notFound().build();
                }
            }
}
