package com.landledger.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "sale_request")
public class SaleRequest {
    @Id private String saleId;
    private String landId;
    private String sellerId;
    private String buyerId;
    private String transferType = "SALE";
    private BigDecimal areaTransferred;
    private BigDecimal salePrice;
    private BigDecimal stampValue;
    private LocalDate agreementDate;
    private String paymentMode;
    private String agreementDocHash;
    private String sellerSignature;
    private String buyerSignature;
    private LocalDateTime expiresAt;
    private String status = "INITIATED";
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getSaleId() { return saleId; }
    public void setSaleId(String v) { saleId = v; }
    public String getLandId() { return landId; }
    public void setLandId(String v) { landId = v; }
    public String getSellerId() { return sellerId; }
    public void setSellerId(String v) { sellerId = v; }
    public String getBuyerId() { return buyerId; }
    public void setBuyerId(String v) { buyerId = v; }
    public String getTransferType() { return transferType; }
    public void setTransferType(String v) { transferType = v; }
    public BigDecimal getAreaTransferred() { return areaTransferred; }
    public void setAreaTransferred(BigDecimal v) { areaTransferred = v; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal v) { salePrice = v; }
    public BigDecimal getStampValue() { return stampValue; }
    public void setStampValue(BigDecimal v) { stampValue = v; }
    public LocalDate getAgreementDate() { return agreementDate; }
    public void setAgreementDate(LocalDate v) { agreementDate = v; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String v) { paymentMode = v; }
    public String getAgreementDocHash() { return agreementDocHash; }
    public void setAgreementDocHash(String v) { agreementDocHash = v; }
    public String getSellerSignature() { return sellerSignature; }
    public void setSellerSignature(String v) { sellerSignature = v; }
    public String getBuyerSignature() { return buyerSignature; }
    public void setBuyerSignature(String v) { buyerSignature = v; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime v) { expiresAt = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { createdAt = v; }
}
