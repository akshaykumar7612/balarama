package com.balarama.app.controller;

import com.balarama.app.dto.request.MachineServiceAreaRequest;
import com.balarama.app.dto.response.ApiResponse;
import com.balarama.app.dto.response.MachineServiceAreaResponse;
import com.balarama.app.service.implementation.MachineServiceAreaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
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

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MachineServiceAreaController {

    private final MachineServiceAreaService service;

    @PostMapping("/machine-service-area")
    public ResponseEntity<ApiResponse<MachineServiceAreaResponse>> create(@Valid @RequestBody MachineServiceAreaRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.create(request)));
    }

    @GetMapping("/machine-service-areas")
    public ResponseEntity<ApiResponse<List<MachineServiceAreaResponse>>> list(
            @RequestParam(value = "machineId", required = false) String machineId,
            @RequestParam(value = "machineServiceAreaId", required = false) String machineServiceAreaId) {
        return ResponseEntity.ok(ApiResponse.success(service.list(machineId, machineServiceAreaId)));
    }

    @GetMapping("/machine-service-area/{machineServiceAreaId}")
    public ResponseEntity<ApiResponse<MachineServiceAreaResponse>> findById(@PathVariable String machineServiceAreaId) {
        return ResponseEntity.ok(ApiResponse.success(service.findByMachineServiceAreaId(machineServiceAreaId)));
    }

    @PutMapping("/machine-service-area")
    public ResponseEntity<ApiResponse<MachineServiceAreaResponse>> update(@Valid @RequestBody MachineServiceAreaRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.update(request)));
    }

    @DeleteMapping("/machine-service-area/{machineServiceAreaId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String machineServiceAreaId) {
        service.deleteByMachineServiceAreaId(machineServiceAreaId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
