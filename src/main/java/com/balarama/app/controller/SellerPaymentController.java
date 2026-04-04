package com.balarama.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.balarama.app.dto.request.SellerPaymentRequest;
import com.balarama.app.dto.response.ApiResponse;
import com.balarama.app.dto.response.SellerPaymentResponse;
import com.balarama.app.service.implementation.SellerPaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SellerPaymentController {

    private final SellerPaymentService service;

    @PostMapping("/seller-payment")
    public ResponseEntity<ApiResponse<SellerPaymentResponse>> create(@Valid @RequestBody SellerPaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.create(request)));
    }

    @GetMapping("/seller-payments")
    public ResponseEntity<ApiResponse<List<SellerPaymentResponse>>> list(
            @RequestParam(value = "sellerId", required = false) Long sellerId) {
        return ResponseEntity.ok(ApiResponse.success(service.list(sellerId)));
    }

    @GetMapping("/seller-payment/by-id")
    public ResponseEntity<ApiResponse<SellerPaymentResponse>> findById(
            @RequestParam("sellerPaymentId") String sellerPaymentId) {
        return ResponseEntity.ok(ApiResponse.success(service.findBySellerPaymentId(sellerPaymentId)));
    }

    @PutMapping("/seller-payment")
    public ResponseEntity<ApiResponse<SellerPaymentResponse>> update(
            @Valid @RequestBody SellerPaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.update(request)));
    }

    @DeleteMapping("/seller-payment")
    public ResponseEntity<ApiResponse<Void>> delete(@RequestParam("sellerPaymentId") String sellerPaymentId) {
        service.delete(sellerPaymentId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
