package com.landledger.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consent")
public class Consent {
    @Id private String consentId;
    private String landId;
    private String ownerId;
    private String grantedTo;
    private String purpose;
    private LocalDateTime expiresAt;
    private String ownerSignature;
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getConsentId() { return consentId; }
    public void setConsentId(String v) { consentId = v; }
    public String getLandId() { return landId; }
    public void setLandId(String v) { landId = v; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String v) { ownerId = v; }
    public String getGrantedTo() { return grantedTo; }
    public void setGrantedTo(String v) { grantedTo = v; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String v) { purpose = v; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime v) { expiresAt = v; }
    public String getOwnerSignature() { return ownerSignature; }
    public void setOwnerSignature(String v) { ownerSignature = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { createdAt = v; }
}
