package com.balarama.app.dto.request;

import com.balarama.app.model.enums.SellerPaymentType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SellerPaymentRequest {
    private String sellerPaymentId;

    @NotBlank
    private String sellerUsername;

    @NotNull
    private SellerPaymentType paymentType;

    @Pattern(regexp = "^\\d{9,18}$", message = "Account number must be 9-18 digits")
    private String accountNumber;

    @Pattern(regexp = "^[A-Za-z]{4}0[A-Za-z0-9]{6}$", message = "IFSC code must be 11 characters")
    private String ifscCode;

    @Size(max = 256)
    private String bankName;

    @Size(max = 256)
    private String branchName;

    @Size(max = 128)
    private String upiId;

    @Pattern(regexp = "^\\d{10}$", message = "UPI number must be 10 digits")
    private String upiNumber;
}
