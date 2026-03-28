package com.payment.handler.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Mirrors the PAIN 001 message produced by the payment-initiation-service.
 * Only the fields needed by this handler are mapped; unknown fields are ignored.
 */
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

    public Pain001Message() {
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public LocalDateTime getCreationDateTime() {
        return creationDateTime;
    }

    public void setCreationDateTime(LocalDateTime creationDateTime) {
        this.creationDateTime = creationDateTime;
    }

    public PaymentInformation getPaymentInformation() {
        return paymentInformation;
    }

    public void setPaymentInformation(PaymentInformation paymentInformation) {
        this.paymentInformation = paymentInformation;
    }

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

        public PaymentInformation() {
        }

        public Account getDebtorAccount() {
            return debtorAccount;
        }

        public void setDebtorAccount(Account debtorAccount) {
            this.debtorAccount = debtorAccount;
        }

        public String getDebtorRoutingNumber() {
            return debtorRoutingNumber;
        }

        public void setDebtorRoutingNumber(String debtorRoutingNumber) {
            this.debtorRoutingNumber = debtorRoutingNumber;
        }

        public String getCreditorRoutingNumber() {
            return creditorRoutingNumber;
        }

        public void setCreditorRoutingNumber(String creditorRoutingNumber) {
            this.creditorRoutingNumber = creditorRoutingNumber;
        }

        public CreditTransferTransaction getCreditTransferTransaction() {
            return creditTransferTransaction;
        }

        public void setCreditTransferTransaction(CreditTransferTransaction creditTransferTransaction) {
            this.creditTransferTransaction = creditTransferTransaction;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CreditTransferTransaction {

        @JsonProperty("paymentId")
        private String paymentId;

        @JsonProperty("creditorAccount")
        private Account creditorAccount;

        @JsonProperty("instructedAmount")
        private Amount instructedAmount;

        public CreditTransferTransaction() {
        }

        public String getPaymentId() {
            return paymentId;
        }

        public void setPaymentId(String paymentId) {
            this.paymentId = paymentId;
        }

        public Account getCreditorAccount() {
            return creditorAccount;
        }

        public void setCreditorAccount(Account creditorAccount) {
            this.creditorAccount = creditorAccount;
        }

        public Amount getInstructedAmount() {
            return instructedAmount;
        }

        public void setInstructedAmount(Amount instructedAmount) {
            this.instructedAmount = instructedAmount;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Account {
        @JsonProperty("iban")
        private String iban;

        public Account() {
        }

        public String getIban() {
            return iban;
        }

        public void setIban(String iban) {
            this.iban = iban;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Amount {
        @JsonProperty("value")
        private BigDecimal value;
        @JsonProperty("currency")
        private String currency;

        public Amount() {
        }

        public BigDecimal getValue() {
            return value;
        }

        public void setValue(BigDecimal value) {
            this.value = value;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }
}
