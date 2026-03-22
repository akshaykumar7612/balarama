package com.balarama.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.balarama.app.dto.request.MachineDriverRequest;
import com.balarama.app.dto.response.ApiResponse;
import com.balarama.app.dto.response.MachineDriverResponse;
import com.balarama.app.service.implementation.MachineDriverService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/machine-drivers")
@RequiredArgsConstructor
public class MachineDriverController {

    private final MachineDriverService service;

    @PostMapping
    public ResponseEntity<ApiResponse<MachineDriverResponse>> create(@Valid @RequestBody MachineDriverRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.create(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MachineDriverResponse>>> list(
            @RequestParam(value = "machineId", required = false) String machineId) {
        return ResponseEntity.ok(ApiResponse.success(service.list(machineId)));
    }

    @GetMapping("/by-id")
    public ResponseEntity<ApiResponse<MachineDriverResponse>> findById(
            @RequestParam("machineDriverId") String machineDriverId) {
        return ResponseEntity.ok(ApiResponse.success(service.findByMachineDriverId(machineDriverId)));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<MachineDriverResponse>> update(@Valid @RequestBody MachineDriverRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.update(request)));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> delete(@RequestParam("machineDriverId") String machineDriverId) {
        service.delete(machineDriverId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
