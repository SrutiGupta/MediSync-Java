package com.medisync.repository;

import com.medisync.model.Bed;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * MongoDB repository for {@link Bed} documents.
 */
public interface BedRepository extends MongoRepository<Bed, String> {
}
