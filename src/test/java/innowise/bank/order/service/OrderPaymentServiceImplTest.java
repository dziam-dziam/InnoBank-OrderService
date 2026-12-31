package innowise.bank.order.service;

import innowise.bank.order.kafka.event.PaymentEvent;
import innowise.bank.order.kafka.event.PaymentEventType;
import innowise.bank.order.kafka.event.PaymentStatus;
import innowise.bank.order.model.entity.OrderEntity;
import innowise.bank.order.repository.OrderRepository;
import innowise.bank.order.service.impl.OrderPaymentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderPaymentServiceImplTest {

    private static final long ORDER_ID = 10L;

    @Mock private OrderRepository orders;
    @InjectMocks private OrderPaymentServiceImpl service;

    @ParameterizedTest
    @CsvSource({"SUCCESS, PAID", "FAILED, PAYMENT_FAILED", "PENDING, PAYMENT_PENDING"})
    void applyPayment_setsOrderStatusFromPaymentStatus(PaymentStatus paymentStatus, String expectedOrderStatus) {
        OrderEntity order = order("NEW");
        when(orders.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.of(order));

        service.applyPayment(event(paymentStatus));

        assertThat(order.getStatus()).isEqualTo(expectedOrderStatus);
    }

    @Test
    void applyPayment_retryAfterFailedPayment_marksOrderPaid() {
        OrderEntity order = order(OrderPaymentService.STATUS_PAYMENT_FAILED);
        when(orders.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.of(order));

        service.applyPayment(event(PaymentStatus.SUCCESS));

        assertThat(order.getStatus()).isEqualTo(OrderPaymentService.STATUS_PAID);
    }

    @Test
    void applyPayment_doesNotDowngradePaidOrder() {
        OrderEntity order = order(OrderPaymentService.STATUS_PAID);
        when(orders.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.of(order));

        service.applyPayment(event(PaymentStatus.FAILED));

        assertThat(order.getStatus()).isEqualTo(OrderPaymentService.STATUS_PAID);
    }

    @Test
    void applyPayment_unknownOrder_isSkipped() {
        when(orders.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.empty());

        service.applyPayment(event(PaymentStatus.SUCCESS));
    }

    @Test
    void applyPayment_eventWithoutOrderId_isSkipped() {
        service.applyPayment(new PaymentEvent(PaymentEventType.CREATE_PAYMENT, "payment-1", null, 7L,
                PaymentStatus.SUCCESS, BigDecimal.TEN, Instant.now()));

        verifyNoInteractions(orders);
    }

    private static PaymentEvent event(PaymentStatus status) {
        return new PaymentEvent(PaymentEventType.CREATE_PAYMENT, "payment-1", ORDER_ID, 7L,
                status, new BigDecimal("49.99"), Instant.parse("2026-12-21T12:00:00Z"));
    }

    private static OrderEntity order(String status) {
        OrderEntity order = new OrderEntity();
        order.setId(ORDER_ID);
        order.setStatus(status);
        return order;
    }
}
