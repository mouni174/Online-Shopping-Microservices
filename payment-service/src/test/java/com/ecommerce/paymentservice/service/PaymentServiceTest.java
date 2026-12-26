package com.ecommerce.paymentservice.service;

import com.ecommerce.paymentservice.entity.Payment;
import com.ecommerce.paymentservice.exception.PaymentNotFoundException;
import com.ecommerce.paymentservice.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void processPaymentSetsSuccessAndPaymentDate() {
        Payment payment = new Payment();
        payment.setOrderId(12L);
        payment.setAmount(new BigDecimal("19.50"));
        payment.setPaymentStatus("CLIENT_STATUS");
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.processPayment(payment);

        assertEquals("SUCCESS", result.getPaymentStatus());
        assertNotNull(result.getPaymentDate());
        assertEquals(12L, result.getOrderId());
        assertEquals(new BigDecimal("19.50"), result.getAmount());
    }

    @Test
    void getPaymentByIdReturnsPayment() {
        Payment payment = new Payment();
        when(paymentRepository.findById(4L)).thenReturn(Optional.of(payment));

        assertEquals(payment, paymentService.getPaymentById(4L));
    }

    @Test
    void getPaymentByIdThrowsWhenMissing() {
        when(paymentRepository.findById(4L)).thenReturn(Optional.empty());

        assertThrows(PaymentNotFoundException.class, () -> paymentService.getPaymentById(4L));
    }
}
