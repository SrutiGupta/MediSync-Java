package com.medisync.controller;

import com.medisync.dto.QueueResponse;
import com.medisync.service.QueueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes prioritized waiting-patient queue endpoints under {@code /api/queue}.
 * Mirrors {@code backend/routes/queue.routes.js} and {@code backend/controllers/queue.controller.js}.
 */
@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @GetMapping
    public ResponseEntity<QueueResponse> getQueue() {
        return ResponseEntity.ok(queueService.getQueue());
    }
}
