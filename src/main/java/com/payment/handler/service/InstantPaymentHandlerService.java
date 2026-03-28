package com.payment.handler.service;

import com.payment.handler.model.PaymentStatusMessage;
import com.payment.handler.model.RoutedPaymentMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class InstantPaymentHandlerService {

        private static final Logger log = LoggerFactory.getLogger(InstantPaymentHandlerService.class);

    private static final String PAYMENT_TYPE_INSTANT = "Instant Payment";

    /**
     * Weighted status distribution for random selection:
     * ACSC 25% | ACTC 25% | ACCP 20% | ACSP 20% | PDNG 10%
     */
    private static final List<StatusEntry> STATUS_POOL = List.of(
            new StatusEntry(PaymentStatusMessage.STATUS_ACSC, "AcceptedSettlementCompleted",
                    "Settlement of the payment has been completed"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACSC, "AcceptedSettlementCompleted",
                    "Settlement of the payment has been completed"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACSC, "AcceptedSettlementCompleted",
                    "Settlement of the payment has been completed — funds transferred successfully"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACTC, "AcceptedTechnicalValidation",
                    "Payment passed all technical validation checks and is accepted for processing"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACTC, "AcceptedTechnicalValidation",
                    "Payment passed all technical validation checks and is accepted for processing"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACTC, "AcceptedTechnicalValidation",
                    "Payment passed all technical validation checks and is accepted for processing"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACCP, "AcceptedCustomerProfile",
                    "Customer and profile checks passed and the payment is accepted"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACCP, "AcceptedCustomerProfile",
                    "Customer and profile checks passed and the payment is accepted"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACSP, "AcceptedSettlementInProcess",
                    "Payment initiation has been accepted and is in execution or settlement processing"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACSP, "AcceptedSettlementInProcess",
                    "Payment initiation has been accepted and is in execution or settlement processing"),
            new StatusEntry(PaymentStatusMessage.STATUS_PDNG, "Pending",
                    "Payment is pending — awaiting settlement window or additional processing")
    );

    private static final Random RANDOM = new Random();

    @Autowired
    private PaymentStatusProducer statusProducer;

    public void handleInstantPayment(RoutedPaymentMessage routedMessage, String incomingRouterId) {
        String paymentId = routedMessage.getOriginalPaymentId();
        String handlerId = "IPH-" + UUID.randomUUID().toString().toUpperCase();
        MDC.put("handlerId", handlerId);

        log.info("[HANDLER] ══════════════════════════════════════════════════");
        log.info("[HANDLER] Processing Instant Payment | paymentId={} | routerId={} | handlerId={}",
                paymentId, incomingRouterId, handlerId);

        // ── Step 1: Verify it is an Instant Payment ───────────────────────────
        if (!PAYMENT_TYPE_INSTANT.equalsIgnoreCase(routedMessage.getPaymentType())) {
            log.warn("[HANDLER] STEP 1 - Skipped: not an Instant Payment | paymentType={} | paymentId={}",
                    routedMessage.getPaymentType(), paymentId);
            return;
        }
        log.info("[HANDLER] STEP 1 - Payment type confirmed: {} | paymentId={}", PAYMENT_TYPE_INSTANT, paymentId);

        // ── Step 2: Random status selection ───────────────────────────────────
        StatusEntry selected = STATUS_POOL.get(RANDOM.nextInt(STATUS_POOL.size()));
        log.info("[HANDLER] STEP 2 - Status randomly selected | paymentId={} | status={} | reason={}",
                paymentId, selected.code(), selected.description());

        // ── Step 3: Extract payment details from original PAIN 001 ───────────
        log.info("[HANDLER] STEP 3 - Extracting original payment details | paymentId={}", paymentId);
        String debtorAccount  = safeGet(() -> routedMessage.getOriginalMessage().getPaymentInformation()
                .getDebtorAccount().getIban());
        String creditorAccount = safeGet(() -> routedMessage.getOriginalMessage().getPaymentInformation()
                .getCreditTransferTransaction().getCreditorAccount().getIban());
        String amount = safeGet(() -> routedMessage.getOriginalMessage().getPaymentInformation()
                .getCreditTransferTransaction().getInstructedAmount().getValue().toPlainString());
        String currency = safeGet(() -> routedMessage.getOriginalMessage().getPaymentInformation()
                .getCreditTransferTransaction().getInstructedAmount().getCurrency());

        // ── Step 4: Build PAIN 002 status message ─────────────────────────────
        log.info("[HANDLER] STEP 4 - Building PAIN 002 status message | paymentId={} | status={}",
                paymentId, selected.code());
        PaymentStatusMessage statusMessage = new PaymentStatusMessage();
        statusMessage.setMessageId(UUID.randomUUID().toString());
        statusMessage.setCreationDateTime(LocalDateTime.now());
        statusMessage.setOriginalMessageId(routedMessage.getOriginalMessageId());
        statusMessage.setOriginalPaymentId(paymentId);
        statusMessage.setRouterId(incomingRouterId);
        statusMessage.setHandlerId(handlerId);
        statusMessage.setPaymentType(routedMessage.getPaymentType());
        statusMessage.setDebtorAccount(debtorAccount);
        statusMessage.setCreditorAccount(creditorAccount);
        statusMessage.setAmount(amount);
        statusMessage.setCurrency(currency);
        statusMessage.setAbaRoutingNumber(routedMessage.getAbaRoutingNumber());
        statusMessage.setTransactionStatus(selected.code());
        statusMessage.setStatusReasonCode(selected.code());
        statusMessage.setStatusReasonDescription(selected.description());
        statusMessage.setProcessedAt(LocalDateTime.now());

        // ── Step 5: Publish PAIN 002 to payment status topic ──────────────────
        log.info("[HANDLER] STEP 5 - Publishing PAIN 002 status | paymentId={} | status={}",
                paymentId, selected.code());
        statusProducer.publishStatus(statusMessage);

        log.info("[HANDLER] ✅ Instant payment handled | paymentId={} | handlerId={} | finalStatus={}",
                paymentId, handlerId, selected.code());
        log.info("[HANDLER] ══════════════════════════════════════════════════");
    }

    private String safeGet(java.util.function.Supplier<String> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            return null;
        }
    }

    private record StatusEntry(String code, String name, String description) {}
}
