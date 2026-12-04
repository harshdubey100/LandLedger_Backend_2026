
package com.landledger.repository;

import com.landledger.model.SaleRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SaleRequestRepository extends JpaRepository<SaleRequest, String> {

    Optional<SaleRequest> findFirstByLandIdAndBuyerIdAndStatusOrderByCreatedAtDesc(
            String landId, String buyerId, String status
    );

    Optional<SaleRequest> findFirstByLandIdAndStatusOrderByCreatedAtDesc(
            String landId, String status
    );

    List<SaleRequest> findByBuyerIdAndStatusOrderByCreatedAtDesc(
            String buyerId, String status
    );

    List<SaleRequest> findBySellerIdOrderByCreatedAtDesc(String sellerId);

    List<SaleRequest> findByStatusOrderByCreatedAtDesc(String status);
}
