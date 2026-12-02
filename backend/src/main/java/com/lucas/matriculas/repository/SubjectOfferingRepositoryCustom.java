package com.lucas.matriculas.repository;

/**
 * Atomic seat operations on an offering, so two students never take the last
 * seat at the same time.
 */
public interface SubjectOfferingRepositoryCustom {

    /**
     * Increments enrolledCount only if the offering is OPEN and has fewer than
     * 60 students, switching it to FULL when it reaches 60. Returns false when
     * no seat was available.
     */
    boolean reserveSeat(String offeringId);

    /** Decrements enrolledCount and switches a FULL offering back to OPEN. */
    void releaseSeat(String offeringId);
}
