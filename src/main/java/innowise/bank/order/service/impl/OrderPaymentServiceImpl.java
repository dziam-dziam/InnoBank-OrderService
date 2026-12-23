package innowise.bank.order.service.impl;

import innowise.bank.order.kafka.event.PaymentEvent;
import innowise.bank.order.model.entity.OrderEntity;
import innowise.bank.order.repository.OrderRepository;
import innowise.bank.order.service.OrderPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Updates order status from payment events. Called by the Kafka consumer, so there is no logged-in
 * user here and, unlike OrderServiceImpl, this class has no @PreAuthorize.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderPaymentServiceImpl implements OrderPaymentService {

    private final OrderRepository orderRepository;

    @Override
    @Transactional("transactionManager")
    public void applyPayment(PaymentEvent event) {
        if (event.orderId() == null || event.status() == null) {
            log.warn("Skipping payment event {} without order id or status", event.paymentId());
            return;
        }

        Optional<OrderEntity> found = orderRepository.findByIdForUpdate(event.orderId());
        if (found.isEmpty()) {
            log.warn("Order {} from payment {} does not exist, skipping", event.orderId(), event.paymentId());
            return;
        }

        OrderEntity order = found.get();
        if (STATUS_PAID.equals(order.getStatus())) {
            log.info("Order {} is already paid, ignoring payment {} with status {}",
                    order.getId(), event.paymentId(), event.status());
            return;
        }

        String newStatus = switch (event.status()) {
            case SUCCESS -> STATUS_PAID;
            case FAILED -> STATUS_PAYMENT_FAILED;
            case PENDING -> STATUS_PAYMENT_PENDING;
        };

        log.info("Order {} status {} -> {} (payment {})", order.getId(), order.getStatus(), newStatus, event.paymentId());
        order.setStatus(newStatus);
    }
}
