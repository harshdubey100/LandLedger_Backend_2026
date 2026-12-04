package com.landledger.service;

import com.landledger.model.*;
import com.landledger.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@Service
public class LandService {
    private final LandParcelRepository lands;
    private final LandRecordSaltRepository salts;
    private final TransactionEventRepository events;
    private final HashService hashes;
    private final ObjectMapper objectMapper;
    private final SecureRandom random = new SecureRandom();

    public LandService(LandParcelRepository lands, LandRecordSaltRepository salts,
                       TransactionEventRepository events, HashService hashes, ObjectMapper objectMapper) {
        this.lands = lands;
        this.salts = salts;
        this.events = events;
        this.hashes = hashes;
        this.objectMapper = objectMapper;
    }

    public LandParcel getLand(String landId) {
        return lands.findById(landId).orElse(null);
    }

    public List<LandParcel> landsForOwner(String ownerId) {
        return lands.findByCurrentOwnerId(ownerId);
    }


    public String calculateHash(LandParcel land, String salt) {
        String boundariesJson = "{}";

        try {
            if (land.getBoundaries() != null) {
                boundariesJson = objectMapper.writeValueAsString(
                        land.getBoundaries()
                );
            }
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException(
                    "Could not serialize land boundaries", ex
            );
        }

        return hashes.makeRecordHash(
                land.getLandId(),
                land.getSurveyNumber(),
                land.getCurrentOwnerId(),
                land.getTotalArea() == null ? "" : land.getTotalArea().toPlainString(),
                land.getLandType(),
                boundariesJson,
                salt
        );
    }


    public boolean verify(String landId) {
        LandParcel land = getLand(landId);
        if (land == null) return false;
        String salt = salts.findById(landId).map(LandRecordSalt::getSalt).orElse("");
        return calculateHash(land, salt).equals(land.getCurrentRecordHash());
    }

    public record PreparedRegistration(LandParcel land, String salt) {}

    public PreparedRegistration prepareRegistration(LandParcel land) {
        String salt = HexFormat.of().formatHex(random.generateSeed(32));
        land.setCurrentStatus("AVAILABLE");
        land.setCurrentRecordHash(calculateHash(land, salt));
        return new PreparedRegistration(land, salt);
    }

    @Transactional
    public LandParcel register(PreparedRegistration prepared, String chainTxId) {
        LandParcel land = prepared.land();
        if (land.getCurrentRecordHash() == null || land.getCurrentRecordHash().isBlank()) {
            throw new IllegalArgumentException("Prepare the land record hash before registration.");
        }
        LandParcel saved = lands.save(land);
        LandRecordSalt recordSalt = new LandRecordSalt();
        recordSalt.setLandId(land.getLandId());
        recordSalt.setSalt(prepared.salt());
        salts.save(recordSalt);
        addEvent(land.getLandId(), "REGISTER", land.getCurrentOwnerId(), land.getCurrentOwnerId(),
            null, Map.of("note", "Land registered"), chainTxId);
        return saved;
    }

    @Transactional
    public TransactionEvent addEvent(String landId, String eventType, String initiatedBy,
                                     String approvedBy, String counterparty,
                                     Map<String, Object> details, String chainTxId) {
        String previous = events.findFirstByLandIdOrderByTimestampDesc(landId)
            .map(TransactionEvent::getEventHash).orElse(null);
        String detailsJson;
        try {
            detailsJson = details == null ? "{}" : objectMapper.writeValueAsString(details);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Event details could not be serialized", ex);
        }
        String hash = hashes.makeEventHash(landId, eventType, initiatedBy, approvedBy, previous, detailsJson);

        TransactionEvent event = new TransactionEvent();
        event.setEventId("E-" + System.currentTimeMillis() + "-" + Integer.toHexString(random.nextInt()));
        event.setLandId(landId);
        event.setEventType(eventType);
        event.setInitiatedBy(initiatedBy);
        event.setApprovedBy(approvedBy);
        event.setCounterparty(counterparty);
        try {
            event.setDetails(objectMapper.readTree(detailsJson));
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Invalid event details JSON", ex);
        }
        event.setPreviousEventHash(previous);
        event.setEventHash(hash);
        event.setChainTxId(chainTxId);
        return events.save(event);
    }

    @Transactional
    public LandParcel refreshHash(String landId) {
        LandParcel land = getLand(landId);
        String salt = salts.findById(landId).map(LandRecordSalt::getSalt).orElse("");
        land.setCurrentRecordHash(calculateHash(land, salt));
        return lands.save(land);
    }

    public List<TransactionEvent> history(String landId) {
        return events.findByLandIdOrderByTimestampAsc(landId);
    }
}
