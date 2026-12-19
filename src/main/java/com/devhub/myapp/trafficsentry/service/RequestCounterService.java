package com.devhub.myapp.trafficsentry.service;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class RequestCounterService {
    private final Map<String, Integer> requestCounts = new HashMap<>();
    public int incrementRequestCount(String clientIp) {
        return requestCounts.merge(clientIp, 1, Integer::sum);
    }
}
