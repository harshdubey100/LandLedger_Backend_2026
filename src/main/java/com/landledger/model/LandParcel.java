
package com.landledger.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.JsonNode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "land_parcel")
public class LandParcel {

    @Id
    private String landId;

    private String stateCode;
    private String districtCode;
    private String tehsilCode;
    private String villageCode;
    private String surveyNumber;
    private String subDivisionNumber;
    private BigDecimal totalArea;
    private String areaUnit = "ACRE";
    private String landType;
    private String landUse;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private JsonNode boundaries;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private JsonNode gpsPolygon;

    private String currentStatus = "AVAILABLE";
    private Boolean lienFlag = false;
    private Boolean disputeFlag = false;
    private LocalDateTime createdAt = LocalDateTime.now();
    private String currentOwnerId;
    private String parentLandId;
    private String currentRecordHash;

    public String getLandId() { return landId; }
    public void setLandId(String v) { landId = v; }

    public String getStateCode() { return stateCode; }
    public void setStateCode(String v) { stateCode = v; }

    public String getDistrictCode() { return districtCode; }
    public void setDistrictCode(String v) { districtCode = v; }

    public String getTehsilCode() { return tehsilCode; }
    public void setTehsilCode(String v) { tehsilCode = v; }

    public String getVillageCode() { return villageCode; }
    public void setVillageCode(String v) { villageCode = v; }

    public String getSurveyNumber() { return surveyNumber; }
    public void setSurveyNumber(String v) { surveyNumber = v; }

    public String getSubDivisionNumber() { return subDivisionNumber; }
    public void setSubDivisionNumber(String v) { subDivisionNumber = v; }

    public BigDecimal getTotalArea() { return totalArea; }
    public void setTotalArea(BigDecimal v) { totalArea = v; }

    public String getAreaUnit() { return areaUnit; }
    public void setAreaUnit(String v) { areaUnit = v; }

    public String getLandType() { return landType; }
    public void setLandType(String v) { landType = v; }

    public String getLandUse() { return landUse; }
    public void setLandUse(String v) { landUse = v; }

    public JsonNode getBoundaries() { return boundaries; }
    public void setBoundaries(JsonNode v) { boundaries = v; }

    public JsonNode getGpsPolygon() { return gpsPolygon; }
    public void setGpsPolygon(JsonNode v) { gpsPolygon = v; }

    public String getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(String v) { currentStatus = v; }

    public Boolean getLienFlag() { return lienFlag; }
    public void setLienFlag(Boolean v) { lienFlag = v; }

    public Boolean getDisputeFlag() { return disputeFlag; }
    public void setDisputeFlag(Boolean v) { disputeFlag = v; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { createdAt = v; }

    public String getCurrentOwnerId() { return currentOwnerId; }
    public void setCurrentOwnerId(String v) { currentOwnerId = v; }

    public String getParentLandId() { return parentLandId; }
    public void setParentLandId(String v) { parentLandId = v; }

    public String getCurrentRecordHash() { return currentRecordHash; }
    public void setCurrentRecordHash(String v) { currentRecordHash = v; }
}
