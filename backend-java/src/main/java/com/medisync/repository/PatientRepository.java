package com.medisync.repository;

import com.medisync.model.Patient;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * MongoDB repository for {@link Patient} documents.
 */
public interface PatientRepository extends MongoRepository<Patient, String> {
}
