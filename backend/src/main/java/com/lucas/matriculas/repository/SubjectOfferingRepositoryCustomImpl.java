package com.lucas.matriculas.repository;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import com.lucas.matriculas.enums.OfferingStatus;
import com.lucas.matriculas.model.SubjectOffering;

/**
 * Implements the seat operations with conditional updates. The count only
 * changes when its condition holds in the database, so the limit of 60 is
 * never passed. The status follows in a second update, also conditional, so
 * a reserve and a release running together leave it consistent with the
 * count.
 */
public class SubjectOfferingRepositoryCustomImpl implements SubjectOfferingRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    public SubjectOfferingRepositoryCustomImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public boolean reserveSeat(String offeringId) {
        SubjectOffering reserved = mongoTemplate.findAndModify(
                Query.query(Criteria.where("id").is(offeringId)
                        .and("status").is(OfferingStatus.OPEN)
                        .and("enrolledCount").lt(SubjectOffering.MAX_STUDENTS)),
                new Update().inc("enrolledCount", 1),
                FindAndModifyOptions.options().returnNew(true),
                SubjectOffering.class);

        if (reserved == null) {
            return false;
        }

        if (reserved.getEnrolledCount() >= SubjectOffering.MAX_STUDENTS) {
            mongoTemplate.updateFirst(
                    Query.query(Criteria.where("id").is(offeringId)
                            .and("status").is(OfferingStatus.OPEN)
                            .and("enrolledCount").gte(SubjectOffering.MAX_STUDENTS)),
                    Update.update("status", OfferingStatus.FULL),
                    SubjectOffering.class);
        }

        return true;
    }

    @Override
    public void releaseSeat(String offeringId) {
        mongoTemplate.updateFirst(
                Query.query(Criteria.where("id").is(offeringId).and("enrolledCount").gt(0)),
                new Update().inc("enrolledCount", -1),
                SubjectOffering.class);

        mongoTemplate.updateFirst(
                Query.query(Criteria.where("id").is(offeringId)
                        .and("status").is(OfferingStatus.FULL)
                        .and("enrolledCount").lt(SubjectOffering.MAX_STUDENTS)),
                Update.update("status", OfferingStatus.OPEN),
                SubjectOffering.class);
    }
}
