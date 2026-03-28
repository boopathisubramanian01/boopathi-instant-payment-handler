package com.payment.handler.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mirrors the PAIN 001 message produced by the payment-initiation-service.
 * Only the fields needed by this handler are mapped; unknown fields are ignored.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Pain001Message {

    @JsonProperty("messageId")
    private String messageId;

    @JsonProperty("version")
    private String version;

    @JsonProperty("creationDateTime")
    private LocalDateTime creationDateTime;

    @JsonProperty("paymentInformation")
    private PaymentInformation paymentInformation;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PaymentInformation {

        @JsonProperty("debtorAccount")
        private Account debtorAccount;

        @JsonProperty("debtorRoutingNumber")
        private String debtorRoutingNumber;

        @JsonProperty("creditorRoutingNumber")
        private String creditorRoutingNumber;

        @JsonProperty("creditTransferTransaction")
        private CreditTransferTransaction creditTransferTransaction;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CreditTransferTransaction {

        @JsonProperty("paymentId")
        private String paymentId;

        @JsonProperty("creditorAccount")
        private Account creditorAccount;

        @JsonProperty("instructedAmount")
        private Amount instructedAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Account {
        @JsonProperty("iban")
        private String iban;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Amount {
        @JsonProperty("value")
        private BigDecimal value;
        @JsonProperty("currency")
        private String currency;
    }
}
