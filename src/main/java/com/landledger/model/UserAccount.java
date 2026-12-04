package com.landledger.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_account")
public class UserAccount {
    @Id private String userId;
    @Column(unique = true) private String email;
    private String passwordHash;
    private String organization;
    private String role;
    private String ownerId;
    private String walletAddress;
    private String jurisdiction;
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getUserId() { return userId; }
    public void setUserId(String v) { userId = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String v) { passwordHash = v; }
    public String getOrganization() { return organization; }
    public void setOrganization(String v) { organization = v; }
    public String getRole() { return role; }
    public void setRole(String v) { role = v; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String v) { ownerId = v; }
    public String getWalletAddress() { return walletAddress; }
    public void setWalletAddress(String v) { walletAddress = v; }
    public String getJurisdiction() { return jurisdiction; }
    public void setJurisdiction(String v) { jurisdiction = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { createdAt = v; }
}
