package com.jcover;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "saved_runs")
public class SavedRunEntity {

    @Id
    private String id;

    private String className;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String code;

    private String savedAt;

    @Lob
    @Column(columnDefinition = "CLOB", nullable = false)
    private String payloadJson;

    protected SavedRunEntity() {
    }

    public SavedRunEntity(String id, String className, String code, String savedAt, String payloadJson) {
        this.id = id;
        this.className = className;
        this.code = code;
        this.savedAt = savedAt;
        this.payloadJson = payloadJson;
    }

    public String getId() {
        return id;
    }

    public String getClassName() {
        return className;
    }

    public String getCode() {
        return code;
    }

    public String getSavedAt() {
        return savedAt;
    }

    public String getPayloadJson() {
        return payloadJson;
    }
}