package com.balarama.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.balarama.app.model.SellerPayment;

public interface SellerPaymentRepository extends JpaRepository<SellerPayment, Long> {
    Optional<SellerPayment> findBySellerPaymentId(String sellerPaymentId);

    List<SellerPayment> findBySeller_Id(Long sellerId);
}
