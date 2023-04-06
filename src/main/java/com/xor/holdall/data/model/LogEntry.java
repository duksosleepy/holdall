package com.xor.holdall.data.model;

import javax.persistence.Embeddable;
import java.io.Serializable;
import java.time.LocalDateTime;

@Embeddable
public class LogEntry implements Serializable {
    private String logData;
    private LocalDateTime creationDate;
    private Long byUserId;
    private String byUserName;
    private String byUserFullName;

    public LogEntry() {
    }

    public LogEntry(String logData, Long byUserId, String byUserName, String byUserFullName) {
        this.logData = logData;
        this.creationDate = LocalDateTime.now();
        this.byUserId = byUserId;
        this.byUserName = byUserName;
        this.byUserFullName = byUserFullName;
    }

    public String getLogData() {
        return this.logData;
    }

    public void setLogData(String logData) {
        this.logData = logData;
    }

    public LocalDateTime getCreationDate() {
        return this.creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public Long getByUserId() {
        return this.byUserId;
    }

    public void setByUserId(Long byUserId) {
        this.byUserId = byUserId;
    }

    public String getByUserName() {
        return this.byUserName;
    }

    public void setByUserName(String byUserName) {
        this.byUserName = byUserName;
    }

    public String getByUserFullName() {
        return this.byUserFullName;
    }

    public void setByUserFullName(String byUserFullName) {
        this.byUserFullName = byUserFullName;
    }
}
