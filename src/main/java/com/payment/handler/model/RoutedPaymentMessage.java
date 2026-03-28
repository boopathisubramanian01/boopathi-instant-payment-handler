package com.payment.handler.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Routed payment message consumed from the payment.engine.topic.
 * Published by the payment-router service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
}
