package com.medisync.controller;

import com.medisync.dto.AssignBedRequest;
import com.medisync.dto.BedActionResponse;
import com.medisync.dto.BedResponse;
import com.medisync.dto.CreateBedRequest;
import com.medisync.dto.MessageResponse;
import com.medisync.dto.ReleaseBedRequest;
import com.medisync.dto.UpdateBedRequest;
import com.medisync.model.Bed;
import com.medisync.service.BedService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes hospital bed management endpoints under {@code /api/beds}.
 * Mirrors {@code backend/routes/bed.routes.js} and {@code backend/controllers/bed.controller.js}.
 */
@RestController
@RequestMapping("/api/beds")
public class BedController {

    private final BedService bedService;

    public BedController(BedService bedService) {
        this.bedService = bedService;
    }

    @PostMapping
    public ResponseEntity<BedActionResponse> createBed(@Valid @RequestBody CreateBedRequest request) {
        Bed bed = bedService.createBed(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BedActionResponse("Bed created successfully", bed));
    }

    @GetMapping
    public ResponseEntity<List<BedResponse>> getAllBeds() {
        return ResponseEntity.ok(bedService.getAllBeds());
    }

    @PostMapping("/assign")
    public ResponseEntity<BedActionResponse> assignBed(@Valid @RequestBody AssignBedRequest request) {
        Bed bed = bedService.assignBed(request);
        return ResponseEntity.ok(new BedActionResponse("Bed assigned successfully", bed));
    }

    @PostMapping("/release")
    public ResponseEntity<MessageResponse> releaseBed(@Valid @RequestBody ReleaseBedRequest request) {
        bedService.releaseBed(request);
        return ResponseEntity.ok(new MessageResponse("Bed released successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BedActionResponse> updateBed(
            @PathVariable String id,
            @Valid @RequestBody UpdateBedRequest request
    ) {
        BedResponse bed = bedService.updateBed(id, request);
        return ResponseEntity.ok(new BedActionResponse("Bed updated successfully", bed));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteBed(@PathVariable String id) {
        bedService.deleteBed(id);
        return ResponseEntity.ok(new MessageResponse("Bed deleted successfully"));
    }
}
