package com.landledger.repository;

import com.landledger.model.Consent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;

public interface ConsentRepository extends JpaRepository<Consent, String> {
    Optional<Consent> findFirstByLandIdAndOwnerIdAndGrantedToAndExpiresAtAfter(
        String landId, String ownerId, String grantedTo, LocalDateTime time);
}
