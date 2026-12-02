package com.lucas.matriculas.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import com.lucas.matriculas.enums.BillingNotificationType;

/**
 * Notification sent to the external billing system with the student's active
 * subjects in a semester. Each one replaces the previous notification of the
 * same student and semester; all of them are kept as history.
 */
@Document(collection = "billing_notifications")
@CompoundIndex(name = "student_semester", def = "{'studentId': 1, 'semesterId': 1}")
public class BillingNotification {

    @Id
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Field(targetType = FieldType.OBJECT_ID)
    private String studentId;

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    @Field(targetType = FieldType.OBJECT_ID)
    private String semesterId;

    public String getSemesterId() {
        return semesterId;
    }

    public void setSemesterId(String semesterId) {
        this.semesterId = semesterId;
    }

    private BillingNotificationType type;

    public BillingNotificationType getType() {
        return type;
    }

    public void setType(BillingNotificationType type) {
        this.type = type;
    }

    private List<BillingItem> items = new ArrayList<>();

    public List<BillingItem> getItems() {
        return items;
    }

    public void setItems(List<BillingItem> items) {
        this.items = items;
    }

    private BigDecimal totalAmount;

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    private Instant sentAt;

    public Instant getSentAt() {
        return sentAt;
    }

    public void setSentAt(Instant sentAt) {
        this.sentAt = sentAt;
    }

    /** Builds the notification from the registration's active enrollments. */
    public static BillingNotification from(Registration registration, BillingNotificationType type, Instant now) {
        BillingNotification notification = new BillingNotification();
        notification.setStudentId(registration.getStudentId());
        notification.setSemesterId(registration.getSemesterId());
        notification.setType(type);
        notification.setItems(registration.activeEnrollments().stream()
                .map(BillingItem::from)
                .collect(Collectors.toCollection(ArrayList::new)));
        notification.setTotalAmount(registration.totalAmount());
        notification.setSentAt(now);
        return notification;
    }
}
