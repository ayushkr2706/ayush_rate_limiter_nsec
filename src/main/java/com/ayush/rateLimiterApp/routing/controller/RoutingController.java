package com.ayush.rateLimiterApp.routing.controller;

import com.ayush.rateLimiterApp.routing.dto.RoutingResponseDto;
import com.ayush.rateLimiterApp.routing.service.RoutingService;
import com.ayush.rateLimiterApp.subsidiaryManagement.dto.RoutingRequestDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoutingController {

    private final RoutingService routingService;

    public RoutingController(RoutingService routingService){
        this.routingService = routingService;
    }

    public ResponseEntity<RoutingResponseDto> createRoute(@RequestBody @Valid RoutingRequestDto routingRequestDto){
        routingService.createRoute(routingRequestDto);
        return null;
    }
}
