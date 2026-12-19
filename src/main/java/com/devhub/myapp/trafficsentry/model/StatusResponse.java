package com.devhub.myapp.trafficsentry.model;

public record StatusResponse(
    String serviceName,
    String status,
    String message
) {}
