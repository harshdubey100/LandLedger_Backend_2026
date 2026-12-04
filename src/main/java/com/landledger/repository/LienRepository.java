package com.landledger.repository;

import com.landledger.model.Lien;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LienRepository extends JpaRepository<Lien, String> {
    Optional<Lien> findFirstByLandIdAndBankIdAndStatusOrderByCreatedAtDesc(String landId, String bankId, String status);
}
