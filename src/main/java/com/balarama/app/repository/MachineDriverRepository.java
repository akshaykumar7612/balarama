package com.balarama.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.balarama.app.model.MachineDriver;

public interface MachineDriverRepository extends JpaRepository<MachineDriver, Long> {
    List<MachineDriver> findByMachine_MachineId(String machineId);

    Optional<MachineDriver> findByMachineDriverId(String machineDriverId);
}
