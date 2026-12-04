package com.landledger.repository;

import com.landledger.model.LandParcel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LandParcelRepository extends JpaRepository<LandParcel, String> {

    List<LandParcel> findByCurrentOwnerId(String currentOwnerId);

    List<LandParcel> findByCurrentStatus(String currentStatus);
}