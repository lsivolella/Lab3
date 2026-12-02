package com.lucas.matriculas.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

/** A degree course: name, number of credits and the subjects it is made of. */
@Document(collection = "courses")
public class Course {

    @Id
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Indexed(unique = true)
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    private int credits;

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    @Field(targetType = FieldType.OBJECT_ID)
    private List<String> subjectIds = new ArrayList<>();

    public List<String> getSubjectIds() {
        return subjectIds;
    }

    public void setSubjectIds(List<String> subjectIds) {
        this.subjectIds = subjectIds;
    }

    /** Adds a subject to the course, ignoring duplicates. */
    public void addSubject(String subjectId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void removeSubject(String subjectId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public boolean hasSubject(String subjectId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
