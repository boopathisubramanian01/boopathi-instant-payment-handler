package com.payment.handler.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Routed payment message consumed from the payment.engine.topic.
 * Published by the payment-router service.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RoutedPaymentMessage {

    @JsonProperty("originalMessageId")
    private String originalMessageId;

    @JsonProperty("originalPaymentId")
    private String originalPaymentId;

    @JsonProperty("paymentType")
    private String paymentType; // "Instant Payment" or "Ach Payment"

    @JsonProperty("abaRoutingNumber")
    private String abaRoutingNumber;

    @JsonProperty("routingDecisionReason")
    private String routingDecisionReason;

    @JsonProperty("routerId")
    private String routerId;

    @JsonProperty("originalMessage")
    private Pain001Message originalMessage;

    public RoutedPaymentMessage() {
    }

    public String getOriginalMessageId() {
        return originalMessageId;
    }

    public void setOriginalMessageId(String originalMessageId) {
        this.originalMessageId = originalMessageId;
    }

    public String getOriginalPaymentId() {
        return originalPaymentId;
    }

    public void setOriginalPaymentId(String originalPaymentId) {
        this.originalPaymentId = originalPaymentId;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public String getAbaRoutingNumber() {
        return abaRoutingNumber;
    }

    public void setAbaRoutingNumber(String abaRoutingNumber) {
        this.abaRoutingNumber = abaRoutingNumber;
    }

    public String getRoutingDecisionReason() {
        return routingDecisionReason;
    }

    public void setRoutingDecisionReason(String routingDecisionReason) {
        this.routingDecisionReason = routingDecisionReason;
    }

    public String getRouterId() {
        return routerId;
    }

    public void setRouterId(String routerId) {
        this.routerId = routerId;
    }

    public Pain001Message getOriginalMessage() {
        return originalMessage;
    }

    public void setOriginalMessage(Pain001Message originalMessage) {
        this.originalMessage = originalMessage;
    }
}
