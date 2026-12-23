package innowise.bank.order.kafka.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Message published by Payment Service. Field names must match the producer's PaymentEvent.
 */
public record PaymentEvent(
        PaymentEventType eventType,
        String paymentId,
        Long orderId,
        Long userId,
        PaymentStatus status,
        BigDecimal paymentAmount,
        Instant timestamp
) {
}
