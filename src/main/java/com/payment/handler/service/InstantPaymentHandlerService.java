package com.payment.handler.service;

import com.payment.handler.model.PaymentStatusMessage;
import com.payment.handler.model.RoutedPaymentMessage;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Service
public class InstantPaymentHandlerService {

    private static final String PAYMENT_TYPE_INSTANT = "Instant Payment";

    /**
     * Weighted status distribution for random selection:
     * ACTC 40% | RGTC 30% | SCHD 20% | PDNG 10%
     */
    private static final List<StatusEntry> STATUS_POOL = List.of(
            new StatusEntry(PaymentStatusMessage.STATUS_ACTC, "AcceptedTechnicalValidation",
                    "Payment passed all technical validation checks and is accepted for processing"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACTC, "AcceptedTechnicalValidation",
                    "Payment passed all technical validation checks and is accepted for processing"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACTC, "AcceptedTechnicalValidation",
                    "Payment passed all technical validation checks and is accepted for processing"),
            new StatusEntry(PaymentStatusMessage.STATUS_ACTC, "AcceptedTechnicalValidation",
                    "Payment passed all technical validation checks and is accepted for processing"),
            new StatusEntry(PaymentStatusMessage.STATUS_RGTC, "ReceivedGatewayComplete",
                    "Payment has been received and processed by the instant payment gateway"),
            new StatusEntry(PaymentStatusMessage.STATUS_RGTC, "ReceivedGatewayComplete",
                    "Payment has been received and processed by the instant payment gateway"),
            new StatusEntry(PaymentStatusMessage.STATUS_RGTC, "ReceivedGatewayComplete",
                    "Payment has been received and processed by the instant payment gateway"),
            new StatusEntry(PaymentStatusMessage.STATUS_SCHD, "Scheduled",
                    "Payment has been scheduled for settlement in the next available processing window"),
            new StatusEntry(PaymentStatusMessage.STATUS_SCHD, "Scheduled",
                    "Payment has been scheduled for settlement in the next available processing window"),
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
        PaymentStatusMessage statusMessage = PaymentStatusMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .creationDateTime(LocalDateTime.now())
                .originalMessageId(routedMessage.getOriginalMessageId())
                .originalPaymentId(paymentId)
                .routerId(incomingRouterId)
                .handlerId(handlerId)
                .paymentType(routedMessage.getPaymentType())
                .debtorAccount(debtorAccount)
                .creditorAccount(creditorAccount)
                .amount(amount)
                .currency(currency)
                .abaRoutingNumber(routedMessage.getAbaRoutingNumber())
                .transactionStatus(selected.code())
                .statusReasonCode(selected.code())
                .statusReasonDescription(selected.description())
                .processedAt(LocalDateTime.now())
                .build();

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
