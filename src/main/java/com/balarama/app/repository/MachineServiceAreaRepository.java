package com.balarama.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.balarama.app.model.MachineServiceArea;

public interface MachineServiceAreaRepository extends JpaRepository<MachineServiceArea, Long> {
    List<MachineServiceArea> findByMachine_MachineId(String machineId);
    List<MachineServiceArea> findByPincodeMaster_Id(Long pincodeMasterId);

    Optional<MachineServiceArea> findByMachineServiceAreaId(String machineServiceAreaId);

    boolean existsByMachineServiceAreaId(String machineServiceAreaId);
}
