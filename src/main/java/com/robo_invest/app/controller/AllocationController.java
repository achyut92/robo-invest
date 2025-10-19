package com.robo_invest.app.controller;

import com.robo_invest.app.service.AllocationService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping(value = "/allocate", produces = MediaType.APPLICATION_JSON_VALUE)
public class AllocationController {

    AllocationService allocationService;

     AllocationController(AllocationService allocationService){
        this.allocationService = allocationService;
    }

    @PostMapping(path = "/{customerId}")
    public ResponseEntity<Map<Long, BigDecimal>> allocate(@PathVariable("customerId") Long customerId) {
        return ResponseEntity.ok(allocationService.allocate(customerId));
    }
}
