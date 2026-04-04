package com.balarama.app.service.implementation;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.balarama.app.dto.request.SellerPaymentRequest;
import com.balarama.app.dto.response.SellerPaymentResponse;
import com.balarama.app.model.SellerPayment;
import com.balarama.app.model.User;
import com.balarama.app.model.enums.SellerPaymentType;
import com.balarama.app.repository.SellerPaymentRepository;
import com.balarama.app.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SellerPaymentService {
    private final SellerPaymentRepository repository;
    private final UserRepository userRepository;

    @Transactional
    public SellerPaymentResponse create(SellerPaymentRequest request) {
        User seller = getSellerByUsername(request.getSellerUsername());
        SellerPayment payment = new SellerPayment();
        payment.setSeller(seller);
        applyRequest(payment, request);
        return toResponse(repository.save(payment));
    }

    @Transactional(readOnly = true)
    public List<SellerPaymentResponse> list(Long sellerId) {
        List<SellerPayment> payments;
        if (sellerId != null) {
            payments = repository.findBySeller_Id(sellerId);
        } else {
            payments = repository.findAll();
        }
        return payments.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SellerPaymentResponse findBySellerPaymentId(String sellerPaymentId) {
        return toResponse(getBySellerPaymentId(sellerPaymentId));
    }

    @Transactional
    public SellerPaymentResponse update(SellerPaymentRequest request) {
        if (request.getSellerPaymentId() == null || request.getSellerPaymentId().isBlank()) {
            throw new IllegalArgumentException("Seller payment id must be provided for update");
        }
        SellerPayment payment = getBySellerPaymentId(request.getSellerPaymentId());
        if (request.getSellerUsername() != null && !request.getSellerUsername().isBlank()
                && !request.getSellerUsername().equals(payment.getSeller().getUsername())) {
            payment.setSeller(getSellerByUsername(request.getSellerUsername()));
        }
        applyRequest(payment, request);
        return toResponse(repository.save(payment));
    }

    @Transactional
    public void delete(String sellerPaymentId) {
        SellerPayment payment = getBySellerPaymentId(sellerPaymentId);
        repository.delete(payment);
    }

    private void applyRequest(SellerPayment payment, SellerPaymentRequest request) {
        SellerPaymentType paymentType = request.getPaymentType();
        if (paymentType == null) {
            throw new IllegalArgumentException("Payment type must be provided");
        }
        payment.setPaymentType(paymentType);

        switch (paymentType) {
            case BANK_ACCOUNT -> applyBankDetails(payment, request);
            case UPI_ID -> applyUpiId(payment, request);
            case UPI_NUMBER -> applyUpiNumber(payment, request);
            default -> throw new IllegalArgumentException("Unsupported payment type");
        }
    }

    private void applyBankDetails(SellerPayment payment, SellerPaymentRequest request) {
        String accountNumber = trimToNull(request.getAccountNumber());
        String ifscCode = trimToNull(request.getIfscCode());
        String bankName = trimToNull(request.getBankName());
        String branchName = trimToNull(request.getBranchName());

        if (accountNumber == null || ifscCode == null || bankName == null || branchName == null) {
            throw new IllegalArgumentException("Bank account details are required");
        }

        payment.setAccountNumber(accountNumber);
        payment.setIfscCode(ifscCode.toUpperCase());
        payment.setBankName(bankName);
        payment.setBranchName(branchName);
        payment.setUpiId(null);
        payment.setUpiNumber(null);
    }

    private void applyUpiId(SellerPayment payment, SellerPaymentRequest request) {
        String upiId = trimToNull(request.getUpiId());
        if (upiId == null) {
            throw new IllegalArgumentException("UPI id is required");
        }
        payment.setUpiId(upiId);
        payment.setUpiNumber(null);
        payment.setAccountNumber(null);
        payment.setIfscCode(null);
        payment.setBankName(null);
        payment.setBranchName(null);
    }

    private void applyUpiNumber(SellerPayment payment, SellerPaymentRequest request) {
        String upiNumber = trimToNull(request.getUpiNumber());
        if (upiNumber == null) {
            throw new IllegalArgumentException("UPI number is required");
        }
        payment.setUpiNumber(upiNumber);
        payment.setUpiId(null);
        payment.setAccountNumber(null);
        payment.setIfscCode(null);
        payment.setBankName(null);
        payment.setBranchName(null);
    }

    private SellerPayment getBySellerPaymentId(String sellerPaymentId) {
        if (sellerPaymentId == null || sellerPaymentId.isBlank()) {
            throw new IllegalArgumentException("Seller payment id must be provided");
        }
        return repository.findBySellerPaymentId(sellerPaymentId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Seller payment not found for id: " + sellerPaymentId));
    }

    private User getSellerByUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Seller username must be provided");
        }
        return userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Seller not found for username: " + username));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private SellerPaymentResponse toResponse(SellerPayment payment) {
        User seller = payment.getSeller();
        return SellerPaymentResponse.builder()
                .sellerPaymentId(payment.getSellerPaymentId())
                .sellerUsername(seller.getUsername())
                .sellerName(seller.getFullName())
                .sellerMobile(seller.getMobile())
                .paymentType(payment.getPaymentType())
                .accountNumber(payment.getAccountNumber())
                .ifscCode(payment.getIfscCode())
                .bankName(payment.getBankName())
                .branchName(payment.getBranchName())
                .upiId(payment.getUpiId())
                .upiNumber(payment.getUpiNumber())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
