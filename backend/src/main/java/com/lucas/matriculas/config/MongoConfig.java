package com.lucas.matriculas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;

/**
 * Enables {@code @Transactional} on MongoDB. Enrolling, cancelling and closing
 * the enrollment period change more than one document (offerings and
 * registrations), so they must commit or roll back together. Atlas runs as a
 * replica set, which supports multi-document transactions.
 */
@Configuration
public class MongoConfig {

    @Bean
    MongoTransactionManager transactionManager(MongoDatabaseFactory databaseFactory) {
        return new MongoTransactionManager(databaseFactory);
    }

}
