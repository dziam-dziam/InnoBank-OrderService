package innowise.bank.order.kafka;

import innowise.bank.order.kafka.consumer.PaymentEventConsumer;
import innowise.bank.order.kafka.event.PaymentEvent;
import innowise.bank.order.kafka.event.PaymentEventType;
import innowise.bank.order.kafka.event.PaymentStatus;
import innowise.bank.order.service.OrderPaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class PaymentEventConsumerTest {

    @Mock private OrderPaymentService orderPaymentService;
    @InjectMocks private PaymentEventConsumer consumer;

    @Test
    void consume_createPaymentEvent_isPassedToService() {
        PaymentEvent event = new PaymentEvent(PaymentEventType.CREATE_PAYMENT, "payment-1", 10L, 7L,
                PaymentStatus.SUCCESS, BigDecimal.TEN, Instant.now());

        consumer.consume(event);

        verify(orderPaymentService).applyPayment(event);
    }

    @Test
    void consume_eventWithoutType_isIgnored() {
        consumer.consume(new PaymentEvent(null, "payment-1", 10L, 7L, PaymentStatus.SUCCESS, BigDecimal.TEN, Instant.now()));

        verifyNoInteractions(orderPaymentService);
    }
}
