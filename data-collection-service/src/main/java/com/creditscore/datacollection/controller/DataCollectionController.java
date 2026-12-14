package com.creditscore.datacollection.controller;

import com.creditscore.common.security.AccessGuard;
import com.creditscore.common.security.AuthUser;
import com.creditscore.datacollection.dto.SubmissionRequest;
import com.creditscore.datacollection.dto.SubmissionResponse;
import com.creditscore.datacollection.service.DataCollectionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/data")
public class DataCollectionController {

    private final DataCollectionService service;

    public DataCollectionController(DataCollectionService service) { this.service = service; }

    /** Accepts financial data, normalises it and publishes it to Kafka for the scoring service. */
    @PostMapping("/financial")
    public ResponseEntity<SubmissionResponse> submit(@Valid @RequestBody SubmissionRequest request) {
        AuthUser caller = AccessGuard.current();
        if (request.getUserId() != null) {
            AccessGuard.requireSelfOrOfficer(request.getUserId());
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.submit(request, caller));
    }
}
