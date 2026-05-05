package com.innowise.payment.service;

import com.innowise.externalApiMock.RandomGeneratorService;
import com.innowise.payment.dao.enums.Status;
import com.innowise.payment.dao.model.Payment;
import com.innowise.payment.dao.repository.PaymentRepository;
import com.innowise.payment.exceptions.NoDataAboutPaymentException;
import com.innowise.payment.service.dto.PaymentDto;
import com.innowise.payment.service.mapper.PaymentMapper;
import org.bson.types.Decimal128;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentMapper paymentMapper;

    @Mock
    private RandomGeneratorService randomGeneratorService;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Payment payment;
    private PaymentDto paymentDto;

    @BeforeEach
    void setUp() {
        String id = UUID.randomUUID().toString();
        String orderId = UUID.randomUUID().toString();
        String userId = UUID.randomUUID().toString();

        payment = Payment.builder()
                .id(id)
                .orderId(orderId)
                .userId(userId)
                .status(Status.SUCCESS)
                .timestamp(Instant.now())
                .paymentAmount(new Decimal128(500))
                .build();

        paymentDto = PaymentDto.builder()
                .id(id)
                .orderId(orderId)
                .userId(userId)
                .status(Status.SUCCESS)
                .paymentAmount(new BigDecimal("100.00"))
                .build();
    }


    @Test
    void createPayment_ShouldSaveAndReturnDto() {
        when(paymentMapper.dtoToModel(any(PaymentDto.class))).thenReturn(payment);
        when(randomGeneratorService.setRandomPaymentStatus()).thenReturn(Status.SUCCESS);
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
        when(paymentMapper.modelToDto(any(Payment.class))).thenReturn(paymentDto);

        PaymentDto result = paymentService.createPayment(paymentDto);

        assertNotNull(result);
        assertEquals(Status.SUCCESS, result.getStatus());
        verify(paymentRepository).save(any(Payment.class));
    }


    @Test
    void getPaymentsByFilters_AllNull_ShouldReturnAll() {
        Page<Payment> paymentPage = new PageImpl<>(List.of(payment));
        when(paymentRepository.findAll(any(Pageable.class))).thenReturn(paymentPage);
        when(paymentMapper.modelToDto(any(Payment.class))).thenReturn(paymentDto);

        Page<PaymentDto> result = paymentService.getPaymentsByUserIdOrIdOrderIdOrStatus(
                null, null, null, Pageable.unpaged());

        assertEquals(1, result.getTotalElements());
        verify(paymentRepository).findAll(any(Pageable.class));
    }

    @Test
    void getPaymentsByFilters_WithFilters_ShouldFilter() {
        Page<Payment> paymentPage = new PageImpl<>(List.of(payment));
        when(paymentRepository.findWithFilter(eq("user123"), eq("order123"), eq(Status.SUCCESS), any(Pageable.class)))
                .thenReturn(paymentPage);
        when(paymentMapper.modelToDto(any(Payment.class))).thenReturn(paymentDto);

        Page<PaymentDto> result = paymentService.getPaymentsByUserIdOrIdOrderIdOrStatus(
                "user123", "order123", Status.SUCCESS, Pageable.unpaged());

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void totalSumCurrentUserWithDateRange_ShouldReturnSum() {
        Instant start = Instant.now().minusSeconds(3600);
        Instant end = Instant.now();
        Decimal128 decimal128 = new Decimal128(new BigDecimal("150.00"));

        when(paymentRepository.sumAmountByUserIdAndDateRange(eq("user123"), any(), any()))
                .thenReturn(decimal128);

        BigDecimal result = paymentService.totalSumCurrentUserWithDateRange("user123", start, end);

        assertEquals(new BigDecimal("150.00"), result);
    }

    @Test
    void totalSumCurrentUserWithDateRange_NullResult_ShouldThrowException() {
        Instant start = Instant.now().minusSeconds(3600);
        Instant end = Instant.now();

        when(paymentRepository.sumAmountByUserIdAndDateRange(any(), any(), any()))
                .thenReturn(null);

        assertThrows(NoDataAboutPaymentException.class,
                () -> paymentService.totalSumCurrentUserWithDateRange("user123", start, end));
    }

    @Test
    void totalSumFromAllUsersWithDateRange_ShouldReturnSum() {
        Instant start = Instant.now().minusSeconds(3600);
        Instant end = Instant.now();
        Decimal128 decimal128 = new Decimal128(new BigDecimal("500.00"));

        when(paymentRepository.sumAllUsersByDateRange(any(), any())).thenReturn(decimal128);

        BigDecimal result = paymentService.totalSumFromAllUsersWithDateRange(start, end);

        assertEquals(new BigDecimal("500.00"), result);
    }

    @Test
    void totalSumFromAllUsersWithDateRange_NullResult_ShouldThrowException() {
        when(paymentRepository.sumAllUsersByDateRange(any(), any())).thenReturn(null);

        assertThrows(NoDataAboutPaymentException.class,
                () -> paymentService.totalSumFromAllUsersWithDateRange(
                        Instant.now().minusSeconds(3600), Instant.now()));
    }
}