package com.balarama.app.dto.response;

import java.time.OffsetDateTime;

import com.balarama.app.model.enums.SellerPaymentType;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SellerPaymentResponse {
    String sellerPaymentId;
    String sellerUsername;
    String sellerName;
    String sellerMobile;
    SellerPaymentType paymentType;
    String accountNumber;
    String ifscCode;
    String bankName;
    String branchName;
    String upiId;
    String upiNumber;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    OffsetDateTime createdAt;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    OffsetDateTime updatedAt;
}
