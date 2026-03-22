package com.balarama.app.repository;

import com.balarama.app.model.MachineRegistry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MachineRegistryRepository extends JpaRepository<MachineRegistry, Long> {
    Optional<MachineRegistry> findByMachineId(String machineId);
}