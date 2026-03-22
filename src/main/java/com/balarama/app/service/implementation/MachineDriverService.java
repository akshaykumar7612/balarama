package com.balarama.app.service.implementation;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.balarama.app.dto.request.MachineDriverRequest;
import com.balarama.app.dto.response.MachineDriverResponse;
import com.balarama.app.model.MachineDriver;
import com.balarama.app.model.MachineRegistry;
import com.balarama.app.model.enums.DriverType;
import com.balarama.app.repository.MachineDriverRepository;
import com.balarama.app.repository.MachineRegistryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MachineDriverService {
    private final MachineDriverRepository repository;
    private final MachineRegistryRepository machineRepository;

    @Transactional
    public MachineDriverResponse create(MachineDriverRequest request) {
        MachineRegistry machine = getMachineByMachineId(request.getMachineId());
        MachineDriver driver = new MachineDriver();
        driver.setMachine(machine);
        applyRequest(driver, machine, request);
        return toResponse(repository.save(driver));
    }

    @Transactional(readOnly = true)
    public MachineDriverResponse findByMachineDriverId(String machineDriverId) {
        return toResponse(getByMachineDriverId(machineDriverId));
    }

    @Transactional(readOnly = true)
    public List<MachineDriverResponse> list(String machineId) {
        List<MachineDriver> drivers;
        if (machineId != null && !machineId.isBlank()) {
            drivers = repository.findByMachine_MachineId(machineId.trim());
        } else {
            drivers = repository.findAll();
        }
        return drivers.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public MachineDriverResponse update(MachineDriverRequest request) {
        MachineDriver driver = getByMachineDriverId(request.getMachineDriverId());
        MachineRegistry machine = driver.getMachine();
        if (request.getMachineId() != null && !request.getMachineId().isBlank()
                && !machine.getMachineId().equals(request.getMachineId().trim())) {
            machine = getMachineByMachineId(request.getMachineId());
            driver.setMachine(machine);
        }
        applyRequest(driver, machine, request);
        return toResponse(repository.save(driver));
    }

    @Transactional
    public void delete(String machineDriverId) {
        MachineDriver driver = getByMachineDriverId(machineDriverId);
        repository.delete(driver);
    }

    private MachineDriver getByMachineDriverId(String machineDriverId) {
        if (machineDriverId == null || machineDriverId.isBlank()) {
            throw new IllegalArgumentException("Machine driver id must be provided");
        }
        return repository.findByMachineDriverId(machineDriverId.trim())
                .orElseThrow(
                        () -> new IllegalArgumentException("Machine driver not found for id: " + machineDriverId));
    }

    private MachineRegistry getMachineByMachineId(String machineId) {
        if (machineId == null || machineId.isBlank()) {
            throw new IllegalArgumentException("Machine id must be provided");
        }
        return machineRepository.findByMachineId(machineId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Machine not found for id: " + machineId));
    }

    private void applyRequest(MachineDriver driver, MachineRegistry machine, MachineDriverRequest request) {
        DriverType driverType = request.getDriverType();
        if (driverType == null) {
            throw new IllegalArgumentException("Driver type must be provided");
        }
        driver.setDriverType(driverType);

        String driverName = request.getDriverName();
        String driverMobile = request.getDriverMobile();
        boolean isSelf = driverType == DriverType.SELF;

        if (isSelf) {
            if ((driverName == null || driverName.isBlank()) && machine.getSeller() != null) {
                driverName = machine.getSeller().getFullName();
            }
            if ((driverMobile == null || driverMobile.isBlank()) && machine.getSeller() != null) {
                driverMobile = machine.getSeller().getMobile();
            }
        }

        if (driverName == null || driverName.isBlank()) {
            throw new IllegalArgumentException("Driver name is required");
        }
        if (driverMobile == null || driverMobile.isBlank()) {
            throw new IllegalArgumentException("Driver mobile is required");
        }

        driver.setDriverName(driverName.trim());
        driver.setDriverMobile(driverMobile.trim());
    }

    private MachineDriverResponse toResponse(MachineDriver driver) {
        return MachineDriverResponse.builder()
                .machineDriverId(driver.getMachineDriverId())
                .machineId(driver.getMachine().getMachineId())
                .machineName(driver.getMachine().getMachineName())
                .driverType(driver.getDriverType())
                .driverName(driver.getDriverName())
                .driverMobile(driver.getDriverMobile())
                .createdAt(driver.getCreatedAt())
                .updatedAt(driver.getUpdatedAt())
                .build();
    }
}
