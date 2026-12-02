package com.lucas.matriculas.repository;

import org.springframework.data.mongodb.core.MongoTemplate;

/** Implements the seat operations with conditional findAndModify updates. */
public class SubjectOfferingRepositoryCustomImpl implements SubjectOfferingRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    public SubjectOfferingRepositoryCustomImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public boolean reserveSeat(String offeringId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void releaseSeat(String offeringId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
