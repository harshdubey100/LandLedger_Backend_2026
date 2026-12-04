
package com.landledger.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.JsonNode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "transaction_event")
public class TransactionEvent {

    @Id
    private String eventId;

    private String landId;
    private String eventType;
    private String initiatedBy;
    private String approvedBy;
    private String counterparty;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private JsonNode details;

    private String previousEventHash;
    private String eventHash;
    private String chainTxId;

    private LocalDateTime timestamp = LocalDateTime.now();

    public String getEventId() { return eventId; }
    public void setEventId(String v) { eventId = v; }

    public String getLandId() { return landId; }
    public void setLandId(String v) { landId = v; }

    public String getEventType() { return eventType; }
    public void setEventType(String v) { eventType = v; }

    public String getInitiatedBy() { return initiatedBy; }
    public void setInitiatedBy(String v) { initiatedBy = v; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String v) { approvedBy = v; }

    public String getCounterparty() { return counterparty; }
    public void setCounterparty(String v) { counterparty = v; }

    public JsonNode getDetails() { return details; }
    public void setDetails(JsonNode v) { details = v; }

    public String getPreviousEventHash() { return previousEventHash; }
    public void setPreviousEventHash(String v) { previousEventHash = v; }

    public String getEventHash() { return eventHash; }
    public void setEventHash(String v) { eventHash = v; }

    public String getChainTxId() { return chainTxId; }
    public void setChainTxId(String v) { chainTxId = v; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime v) { timestamp = v; }
}
