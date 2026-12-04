package com.landledger.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "lien")
public class Lien {
    @Id private String lienId;
    private String landId;
    private String bankId;
    private String loanReference;
    private BigDecimal loanAmount;
    private String status = "ACTIVE";
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime releasedAt;

    public String getLienId() { return lienId; }
    public void setLienId(String v) { lienId = v; }
    public String getLandId() { return landId; }
    public void setLandId(String v) { landId = v; }
    public String getBankId() { return bankId; }
    public void setBankId(String v) { bankId = v; }
    public String getLoanReference() { return loanReference; }
    public void setLoanReference(String v) { loanReference = v; }
    public BigDecimal getLoanAmount() { return loanAmount; }
    public void setLoanAmount(BigDecimal v) { loanAmount = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { createdAt = v; }
    public LocalDateTime getReleasedAt() { return releasedAt; }
    public void setReleasedAt(LocalDateTime v) { releasedAt = v; }
}
