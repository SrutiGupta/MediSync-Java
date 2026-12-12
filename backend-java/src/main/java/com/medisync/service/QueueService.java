package com.medisync.service;

import com.medisync.dto.QueuePatientDto;
import com.medisync.dto.QueueResponse;
import com.medisync.model.Patient;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Computes the prioritized waiting-patient queue using a MongoDB aggregation pipeline.
 * Mirrors {@code backend/controllers/queue.controller.js}.
 */
@Service
public class QueueService {

    private final MongoTemplate mongoTemplate;

    public QueueService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public QueueResponse getQueue() {
        ConditionalOperators.Switch prioritySwitch = ConditionalOperators.switchCases(
                ConditionalOperators.Switch.CaseOperator
                        .when(ComparisonOperators.Eq.valueOf("priority").equalToValue("emergency")).then(1),
                ConditionalOperators.Switch.CaseOperator
                        .when(ComparisonOperators.Eq.valueOf("priority").equalToValue("serious")).then(2),
                ConditionalOperators.Switch.CaseOperator
                        .when(ComparisonOperators.Eq.valueOf("priority").equalToValue("normal")).then(3)
        ).defaultTo(4);

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("status").is("waiting")),
                Aggregation.addFields().addFieldWithValue("priorityValue", prioritySwitch).build(),
                Aggregation.sort(Sort.Direction.ASC, "priorityValue", "arrivalTime"),
                Aggregation.project("name", "priority", "arrivalTime", "status")
        );

        AggregationResults<QueuePatientDto> results =
                mongoTemplate.aggregate(aggregation, Patient.class, QueuePatientDto.class);
        List<QueuePatientDto> patients = results.getMappedResults();

        return new QueueResponse(patients.size(), patients);
    }
}
