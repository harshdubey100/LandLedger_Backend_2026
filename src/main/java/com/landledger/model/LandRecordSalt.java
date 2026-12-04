package com.landledger.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "land_record_salt")
public class LandRecordSalt {
    @Id private String landId;
    private String salt;
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getLandId() { return landId; }
    public void setLandId(String v) { landId = v; }
    public String getSalt() { return salt; }
    public void setSalt(String v) { salt = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { createdAt = v; }
}
