package com.balarama.app.service.implementation;

import com.balarama.app.dto.request.MachineRegistryRequest;
import com.balarama.app.dto.response.MachineRegistryResponse;
import com.balarama.app.model.MachineRegistry;
import com.balarama.app.repository.MachineRegistryRepository;
import com.balarama.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class MachineRegistryService {

    @Autowired
    private MachineRegistryRepository repository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public MachineRegistryResponse createMachineRegistry(MachineRegistryRequest request) {
        var seller = userRepository.findByUsername(request.getSellerUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Seller not found: " + request.getSellerUsername()));

        MachineRegistry machine = new MachineRegistry();
        machine.setMachineId(request.getMachineId());
        machine.setMachineName(request.getMachineName());
        machine.setMachineType(request.getMachineType());
        machine.setManufacturingYear(request.getManufacturingYear());
        machine.setHorsepower(request.getHorsepower());
        machine.setSeller(seller);

        repository.save(machine);
        return repository.findByMachineId(machine.getMachineId())
                .map(this::toResponse)
                .orElseGet(() -> toResponse(machine));
    }

    @Transactional(readOnly = true)
    public Optional<MachineRegistryResponse> getMachineRegistryById(String machineId) {
        return repository.findByMachineId(machineId).map(this::toResponse);
    }

    public MachineRegistryResponse toResponse(MachineRegistry m) {
        return new MachineRegistryResponse(
                m.getMachineId(),
                m.getMachineName(),
                m.getMachineType(),
                m.getManufacturingYear(),
                m.getHorsepower(),
                m.getSeller() != null ? m.getSeller().getUsername() : null,
                m.getCreatedAt()
        );
    }
}
