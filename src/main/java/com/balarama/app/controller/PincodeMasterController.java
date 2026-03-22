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
import org.springframework.web.bind.annotation.RestController;

import com.balarama.app.dto.request.PincodeMasterRequest;
import com.balarama.app.dto.response.ApiResponse;
import com.balarama.app.dto.response.PincodeMasterResponse;
import com.balarama.app.service.implementation.PincodeMasterService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pincode-master")
@RequiredArgsConstructor
public class PincodeMasterController {

    private final PincodeMasterService service;

    @PostMapping
    public ResponseEntity<ApiResponse<PincodeMasterResponse>> create(@Valid @RequestBody PincodeMasterRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.create(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PincodeMasterResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(service.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PincodeMasterResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(service.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PincodeMasterResponse>> update(@PathVariable Long id,
                                                                      @Valid @RequestBody PincodeMasterRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
