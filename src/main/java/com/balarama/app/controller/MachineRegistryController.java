package com.balarama.app.controller;

import com.balarama.app.dto.response.ApiResponse;
import com.balarama.app.model.MachineRegistry;
import com.balarama.app.service.implementation.MachineRegistryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/machine-registry")
public class MachineRegistryController {

    @Autowired
    private MachineRegistryService service;

    @PostMapping
    public ResponseEntity<?> createMachineRegistry(@Valid @RequestBody MachineRegistry machineRegistry) {
        MachineRegistry created = service.createMachineRegistry(machineRegistry);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @GetMapping("/{machineId}")
    public ResponseEntity<?> getMachineRegistry(@PathVariable String machineId) {
        return service.getMachineRegistryById(machineId)
                .map(machine -> ResponseEntity.ok(ApiResponse.success(machine)))
                .orElse(ResponseEntity.status(404).body(ApiResponse.error("Machine not found", "MACHINE_404", null)));
    }
}