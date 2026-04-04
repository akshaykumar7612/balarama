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
@RequestMapping("/api")
@RequiredArgsConstructor
public class MachineDriverController {

    private final MachineDriverService service;

    @PostMapping("/machine-driver")
    public ResponseEntity<ApiResponse<MachineDriverResponse>> create(@Valid @RequestBody MachineDriverRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.create(request)));
    }

    @GetMapping("/machine-drivers")
    public ResponseEntity<ApiResponse<List<MachineDriverResponse>>> list(
            @RequestParam(value = "machineId", required = false) String machineId) {
        return ResponseEntity.ok(ApiResponse.success(service.list(machineId)));
    }

    @GetMapping("/machine-driver/by-id")
    public ResponseEntity<ApiResponse<MachineDriverResponse>> findById(
            @RequestParam("driverId") String driverId) {
        return ResponseEntity.ok(ApiResponse.success(service.findByMachineDriverId(driverId)));
    }

    @PutMapping("/machine-driver")
    public ResponseEntity<ApiResponse<MachineDriverResponse>> update(@Valid @RequestBody MachineDriverRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.update(request)));
    }

    @DeleteMapping("/machine-driver")
    public ResponseEntity<ApiResponse<Void>> delete(@RequestParam("driverId") String driverId) {
        service.delete(driverId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
