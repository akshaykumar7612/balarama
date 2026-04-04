package com.balarama.app.service.implementation;

import com.balarama.app.dto.request.MachineServiceAreaRequest;
import com.balarama.app.dto.response.MachineServiceAreaResponse;
import com.balarama.app.model.MachineRegistry;
import com.balarama.app.model.MachineServiceArea;
import com.balarama.app.model.PincodeMaster;
import com.balarama.app.repository.MachineRegistryRepository;
import com.balarama.app.repository.MachineServiceAreaRepository;
import com.balarama.app.repository.PincodeMasterRepository;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MachineServiceAreaService {
    private final MachineServiceAreaRepository repository;
    private final MachineRegistryRepository machineRepository;
    private final PincodeMasterRepository pincodeMasterRepository;

    @Transactional
    public MachineServiceAreaResponse create(MachineServiceAreaRequest request) {
        MachineServiceArea serviceArea = new MachineServiceArea();
        // Auto-generate the ID
        serviceArea.setMachineServiceAreaId("MSA-" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 8).toUpperCase());
        applyRequest(serviceArea, request);
        return toResponse(repository.save(serviceArea));
    }

    @Transactional(readOnly = true)
    public MachineServiceAreaResponse findByMachineServiceAreaId(String machineServiceAreaId) {
        return repository.findByMachineServiceAreaId(machineServiceAreaId)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Machine service area not found for identifier: " + machineServiceAreaId));
    }

    @Transactional(readOnly = true)
    public MachineServiceAreaResponse findById(Long id) {
        return toResponse(getById(id));
    }

    @Transactional(readOnly = true)
    public List<MachineServiceAreaResponse> list(String machineId, String machineServiceAreaId) {
        if (machineServiceAreaId != null && !machineServiceAreaId.isBlank()) {
            return repository.findByMachineServiceAreaId(machineServiceAreaId)
                    .map(area -> List.of(toResponse(area)))
                    .orElse(Collections.emptyList());
        }

        List<MachineServiceArea> areas;
        if (machineId != null && !machineId.isBlank()) {
            areas = repository.findByMachine_MachineId(machineId);
        } else {
            areas = repository.findAll();
        }
        return areas.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public MachineServiceAreaResponse update(MachineServiceAreaRequest request) {
        MachineServiceArea serviceArea = repository.findByMachineServiceAreaId(request.getMachineServiceAreaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Machine service area not found for identifier: " + request.getMachineServiceAreaId()));
        applyRequest(serviceArea, request);
        return toResponse(repository.save(serviceArea));
    }

    @Transactional
    public void deleteByMachineServiceAreaId(String machineServiceAreaId) {
        MachineServiceArea serviceArea = repository.findByMachineServiceAreaId(machineServiceAreaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Machine service area not found for identifier: " + machineServiceAreaId));
        repository.delete(serviceArea);
    }

    private MachineServiceArea getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Machine service area not found for id: " + id));
    }

    private void applyRequest(MachineServiceArea entity, MachineServiceAreaRequest request) {
        MachineRegistry machine = machineRepository.findByMachineId(request.getMachineId())
                .orElseThrow(() -> new IllegalArgumentException("Machine not found for id: " + request.getMachineId()));
        PincodeMaster master = pincodeMasterRepository.findById(request.getPincodeMasterId())
                .orElseThrow(() -> new IllegalArgumentException("Pincode master not found for id: " + request.getPincodeMasterId()));

        entity.setMachine(machine);
        entity.setPincodeMaster(master);
        entity.setArea(request.getArea());
        entity.setDistrict(request.getDistrict());
        entity.setState(request.getState());
        entity.setServiceRadiusKm(request.getServiceRadiusKm());
        entity.setPricing(request.getPricing());
        entity.setAvailable(request.getAvailable());
    }

    private MachineServiceAreaResponse toResponse(MachineServiceArea entity) {
        return MachineServiceAreaResponse.builder()
                .machineServiceAreaId(entity.getMachineServiceAreaId())
                .machineId(entity.getMachine().getMachineId())
                .machineName(entity.getMachine().getMachineName())
                .pincodeMasterId(entity.getPincodeMaster().getId())
                .pincode(entity.getPincodeMaster().getPincode())
                .area(entity.getArea())
                .district(entity.getDistrict())
                .state(entity.getState())
                .serviceRadiusKm(entity.getServiceRadiusKm())
                .pricing(entity.getPricing())
                .available(entity.getAvailable())
                .build();
    }


}
