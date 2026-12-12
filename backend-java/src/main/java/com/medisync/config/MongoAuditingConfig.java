package com.medisync.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Enables MongoDB auditing so {@code createdAt} and {@code updatedAt} timestamps
 * are automatically populated on all documents.
 * Kept separate from {@link com.medisync.MediSyncApplication} so {@code @WebMvcTest}
 * slices can load without requiring a MongoDB {@code mongoMappingContext}.
 */
@Configuration
@EnableMongoAuditing
public class MongoAuditingConfig {
}
