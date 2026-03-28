package com.payment.handler.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.handler.model.RoutedPaymentMessage;
import com.payment.handler.service.InstantPaymentHandlerService;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Slf4j
@Component
public class PaymentEngineConsumer {

    @Autowired
    private InstantPaymentHandlerService handlerService;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${kafka.topic.payment-engine}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(ConsumerRecord<String, String> record) {
        String key       = record.key();
        long   offset    = record.offset();
        int    partition = record.partition();

        // Extract headers
        String paymentType = extractHeader(record, "payment-type");
        String routerId    = extractHeader(record, "router-message-id");

        MDC.put("traceId",   UUID.randomUUID().toString());
        MDC.put("paymentId", key != null ? key : "N/A");

        try {
            log.info("[CONSUMER] ── Received engine message ──────────────────────────");
            log.info("[CONSUMER] topic={} | partition={} | offset={} | key={} | paymentType={} | routerId={}",
                    record.topic(), partition, offset, key, paymentType, routerId);

            if (!"Instant Payment".equalsIgnoreCase(paymentType)) {
                log.info("[CONSUMER] Skipping non-Instant Payment message | paymentType={} | key={}", paymentType, key);
                return;
            }

            RoutedPaymentMessage routed = objectMapper.readValue(record.value(), RoutedPaymentMessage.class);
            log.info("[CONSUMER] Deserialized RoutedPaymentMessage | originalPaymentId={} | paymentType={}",
                    routed.getOriginalPaymentId(), routed.getPaymentType());

            handlerService.handleInstantPayment(routed, routerId);

        } catch (Exception e) {
            log.error("[CONSUMER] ❌ Failed to process engine message | key={} | partition={} | offset={} | error={}",
                    key, partition, offset, e.getMessage(), e);
        } finally {
            MDC.clear();
        }
    }

    private String extractHeader(ConsumerRecord<String, String> record, String headerName) {
        Header header = record.headers().lastHeader(headerName);
        return header != null ? new String(header.value(), StandardCharsets.UTF_8) : "N/A";
    }
}
