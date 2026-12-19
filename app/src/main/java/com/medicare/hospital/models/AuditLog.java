package com.medicare.hospital.models;

import java.io.Serializable;

public class AuditLog implements Serializable {
    private String logId;
    private String actorUid;
    private String actorName;
    private String actorRole;
    private String action; // e.g., BED_ALLOCATED, DOCTOR_CREATED, BILL_PAID, PRESCRIPTION_ISSUED
    private String targetEntity;
    private String details;
    private long timestamp;

    public AuditLog() {}

    public AuditLog(String logId, String actorUid, String actorName, String actorRole,
                    String action, String targetEntity, String details) {
        this.logId = logId;
        this.actorUid = actorUid;
        this.actorName = actorName;
        this.actorRole = actorRole;
        this.action = action;
        this.targetEntity = targetEntity;
        this.details = details;
        this.timestamp = System.currentTimeMillis();
    }

    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }
    public String getActorUid() { return actorUid; }
    public void setActorUid(String actorUid) { this.actorUid = actorUid; }
    public String getActorName() { return actorName; }
    public void setActorName(String actorName) { this.actorName = actorName; }
    public String getActorRole() { return actorRole; }
    public void setActorRole(String actorRole) { this.actorRole = actorRole; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTargetEntity() { return targetEntity; }
    public void setTargetEntity(String targetEntity) { this.targetEntity = targetEntity; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
