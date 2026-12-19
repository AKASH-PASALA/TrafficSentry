package com.devhub.myapp.trafficsentry.controller;
import com.devhub.myapp.trafficsentry.model.StatusResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
@RestController
public class TrafficController {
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
}
