package com.medicare.hospital.models;

import java.io.Serializable;

public class AppNotification implements Serializable {
    private String notificationId;
    private String targetUserId; // uid or "all" / role
    private String title;
    private String message;
    private String type; // appointment, prescription, billing, stock, system
    private boolean read;
    private long createdAt;

    public AppNotification() {}

    public AppNotification(String id, String targetUserId, String title, String message, String type) {
        this.notificationId = id;
        this.targetUserId = targetUserId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.read = false;
        this.createdAt = System.currentTimeMillis();
    }

    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }
    public String getTargetUserId() { return targetUserId; }
    public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
