package com.emailgenerator.model;

public class AIEmailRequest {

    private String EmailType;
    private String tone;
    private String recipientName;
    private String senderName;
    private String subject;
    private String purpose;
    private String additionalDetails;

    // 🔽 Generate Getters and Setters

    public String getEmailType() {
        return EmailType;
    }

    public void setEmailType(String emailType) {
        this.EmailType = emailType;
    }

    public String getTone() {
        return tone;
    }

    public void setTone(String tone) {
        this.tone = tone;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getAdditionalDetails() {
        return additionalDetails;
    }

    public void setAdditionalDetails(String additionalDetails) {
        this.additionalDetails = additionalDetails;
    }
}