package com.balarama.app.repository;

import com.balarama.app.model.MachineRegistry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MachineRegistryRepository extends JpaRepository<MachineRegistry, Long> {

    @Query("SELECT m FROM MachineRegistry m JOIN FETCH m.seller WHERE m.machineId = :machineId")
    Optional<MachineRegistry> findByMachineId(@Param("machineId") String machineId);

    long countBySeller_Id(Long sellerId);

    @Query("SELECT m FROM MachineRegistry m JOIN FETCH m.seller WHERE m.seller.id = :sellerId")
    List<MachineRegistry> findBySeller_Id(@Param("sellerId") Long sellerId);
}