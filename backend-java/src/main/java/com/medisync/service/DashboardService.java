package com.medisync.service;

import com.medisync.dto.DashboardStatsResponse;
import com.medisync.model.Bed;
import com.medisync.model.Patient;
import com.medisync.repository.PatientRepository;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Computes hospital-wide patient and bed statistics using MongoDB aggregation pipelines.
 * Mirrors {@code backend/controllers/dashboard.controller.js}.
 */
@Service
public class DashboardService {

    private final MongoTemplate mongoTemplate;
    private final PatientRepository patientRepository;

    public DashboardService(MongoTemplate mongoTemplate, PatientRepository patientRepository) {
        this.mongoTemplate = mongoTemplate;
        this.patientRepository = patientRepository;
    }

    public DashboardStatsResponse getStats() {
        Map<String, Long> patientCounts = countByStatus(Patient.class);
        Map<String, Long> bedCounts = countByStatus(Bed.class);
        long totalPatients = patientRepository.count();

        return new DashboardStatsResponse(
                totalPatients,
                patientCounts.getOrDefault("waiting", 0L),
                patientCounts.getOrDefault("admitted", 0L),
                patientCounts.getOrDefault("discharged", 0L),
                bedCounts.getOrDefault("available", 0L),
                bedCounts.getOrDefault("occupied", 0L)
        );
    }

    private Map<String, Long> countByStatus(Class<?> entityClass) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.group("status").count().as("count")
        );

        AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, entityClass, Document.class);
        Map<String, Long> counts = new HashMap<>();
        for (Document doc : results.getMappedResults()) {
            String status = doc.getString("_id");
            Number count = doc.get("count", Number.class);
            if (status != null && count != null) {
                counts.put(status, count.longValue());
            }
        }
        return counts;
    }
}
