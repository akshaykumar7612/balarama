package com.balarama.app.service.implementation;

import com.balarama.app.model.MachineRegistry;
import com.balarama.app.repository.MachineRegistryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class MachineRegistryService {

    @Autowired
    private MachineRegistryRepository repository;

    public MachineRegistry createMachineRegistry(MachineRegistry machineRegistry) {
        return repository.save(machineRegistry);
    }

    public Optional<MachineRegistry> getMachineRegistryById(String machineId) {
        return repository.findByMachineId(machineId);
    }
}