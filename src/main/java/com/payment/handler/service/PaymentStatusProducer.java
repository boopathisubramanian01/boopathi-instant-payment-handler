package com.payment.handler.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.handler.model.PaymentStatusMessage;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
public class PaymentStatusProducer {

    private static final Logger log = LoggerFactory.getLogger(PaymentStatusProducer.class);

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${kafka.topic.payment-status}")
    private String statusTopic;

    public void publishStatus(PaymentStatusMessage statusMessage) {
        String paymentId = statusMessage.getOriginalPaymentId();
        String status    = statusMessage.getTransactionStatus();

        try {
            String payload = objectMapper.writeValueAsString(statusMessage);

            ProducerRecord<String, String> record = new ProducerRecord<>(statusTopic, paymentId, payload);
            record.headers().add("transaction-status",  status.getBytes(StandardCharsets.UTF_8));
            record.headers().add("handler-message-id",  statusMessage.getHandlerId().getBytes(StandardCharsets.UTF_8));
            record.headers().add("original-message-id", statusMessage.getOriginalMessageId().getBytes(StandardCharsets.UTF_8));
            record.headers().add("payment-type",        statusMessage.getPaymentType().getBytes(StandardCharsets.UTF_8));

            log.info("[STATUS-PRODUCER] Publishing PAIN 002 status | paymentId={} | status={} | handlerId={} | topic={}",
                    paymentId, status, statusMessage.getHandlerId(), statusTopic);

            var result = kafkaTemplate.send(record).get(10, TimeUnit.SECONDS);

            log.info("[STATUS-PRODUCER] ✅ PAIN 002 published | paymentId={} | status={} | partition={} | offset={}",
                    paymentId, status,
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());

        } catch (Exception e) {
            log.error("[STATUS-PRODUCER] ❌ Failed to publish PAIN 002 status | paymentId={} | status={} | error={}",
                    paymentId, status, e.getMessage(), e);
            throw new RuntimeException("Failed to publish PAIN 002 status message", e);
        }
    }
}
