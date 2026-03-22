package com.balarama.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.balarama.app.model.PincodeMaster;

public interface PincodeMasterRepository extends JpaRepository<PincodeMaster, Long> {
    Optional<PincodeMaster> findByPincode(String pincode);
    boolean existsByPincode(String pincode);
}
