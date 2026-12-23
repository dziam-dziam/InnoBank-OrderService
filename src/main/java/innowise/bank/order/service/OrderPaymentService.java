package innowise.bank.order.service;

import innowise.bank.order.kafka.event.PaymentEvent;

public interface OrderPaymentService {

    String STATUS_PAID = "PAID";
    String STATUS_PAYMENT_FAILED = "PAYMENT_FAILED";
    String STATUS_PAYMENT_PENDING = "PAYMENT_PENDING";

    void applyPayment(PaymentEvent event);
}
