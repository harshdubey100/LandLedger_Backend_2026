package com.landledger.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "person")
public class Person {
    @Id private String ownerId;
    private String fullName;
    private String fatherOrSpouseName;
    private LocalDate dateOfBirth;
    private String aadhaarRefHash;
    private String phone;
    private String address;
    private String publicKey;
    private String kycStatus = "PENDING";

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String v) { ownerId = v; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { fullName = v; }
    public String getFatherOrSpouseName() { return fatherOrSpouseName; }
    public void setFatherOrSpouseName(String v) { fatherOrSpouseName = v; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate v) { dateOfBirth = v; }
    public String getAadhaarRefHash() { return aadhaarRefHash; }
    public void setAadhaarRefHash(String v) { aadhaarRefHash = v; }
    public String getPhone() { return phone; }
    public void setPhone(String v) { phone = v; }
    public String getAddress() { return address; }
    public void setAddress(String v) { address = v; }
    public String getPublicKey() { return publicKey; }
    public void setPublicKey(String v) { publicKey = v; }
    public String getKycStatus() { return kycStatus; }
    public void setKycStatus(String v) { kycStatus = v; }
}
