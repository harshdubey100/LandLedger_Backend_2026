package com.landledger.repository;

import com.landledger.model.TransactionEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TransactionEventRepository extends JpaRepository<TransactionEvent, String> {
    List<TransactionEvent> findByLandIdOrderByTimestampAsc(String landId);
    Optional<TransactionEvent> findFirstByLandIdOrderByTimestampDesc(String landId);
}
