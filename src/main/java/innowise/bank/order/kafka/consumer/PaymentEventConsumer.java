package innowise.bank.order.kafka.consumer;

import innowise.bank.order.kafka.event.PaymentEvent;
import innowise.bank.order.kafka.event.PaymentEventType;
import innowise.bank.order.service.OrderPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final OrderPaymentService orderPaymentService;

    @KafkaListener(topics = "${app.kafka.topics.payment-events}")
    public void consume(PaymentEvent event) {
        if (event.eventType() != PaymentEventType.CREATE_PAYMENT) {
            log.debug("Ignoring payment event of type {}", event.eventType());
            return;
        }

        log.info("Received CREATE_PAYMENT for order {} with status {}", event.orderId(), event.status());
        orderPaymentService.applyPayment(event);
    }
}
