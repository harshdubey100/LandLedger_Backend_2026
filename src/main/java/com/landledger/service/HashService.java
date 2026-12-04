package com.landledger.service;

import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class HashService {
    public String makeRecordHash(String landId, String surveyNumber, String ownerRef,
                                 String totalArea, String landType, String boundaries, String salt) {
        String value = String.join("|",
            n(landId), n(surveyNumber), n(ownerRef), n(totalArea), n(landType), n(boundaries), n(salt));
        return sha256(value);
    }

    public String makeEventHash(String landId, String eventType, String initiatedBy,
                                String approvedBy, String previousEventHash, String details) {
        return sha256(String.join("|",
            n(landId), n(eventType), n(initiatedBy), n(approvedBy), n(previousEventHash), n(details)));
    }

    public String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : bytes) result.append(String.format("%02x", b));
            return result.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private String n(String value) { return value == null ? "" : value; }
}
