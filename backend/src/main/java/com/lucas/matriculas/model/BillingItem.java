package com.lucas.matriculas.model;

import java.math.BigDecimal;

/** A subject billed in a notification. Embedded in BillingNotification. */
public class BillingItem {

    private String subjectCode;

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    private String subjectName;

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    private int credits;

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    private BigDecimal price;

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /** The subject of an active enrollment, with the price copied when enrolling. */
    public static BillingItem from(Enrollment enrollment) {
        BillingItem item = new BillingItem();
        item.setSubjectCode(enrollment.getSubjectCode());
        item.setSubjectName(enrollment.getSubjectName());
        item.setCredits(enrollment.getCredits());
        item.setPrice(enrollment.getPrice());
        return item;
    }
}
