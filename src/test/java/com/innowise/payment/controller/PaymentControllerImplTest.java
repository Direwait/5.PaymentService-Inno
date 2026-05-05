package com.innowise.payment.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.innowise.payment.dao.enums.Status;
import com.innowise.payment.dao.model.Payment;
import com.innowise.payment.dao.repository.PaymentRepository;
import com.innowise.payment.service.dto.PaymentDto;
import org.bson.types.Decimal128;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WithMockUser(roles = {"USER", "ADMIN"})
class PaymentControllerImplTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PaymentRepository paymentRepository;

    @AfterEach
    void tearDown() {
        paymentRepository.deleteAll();
    }

    @Test
    void createPayment_ShouldReturn201AndPaymentDto() throws Exception {
        PaymentDto request = PaymentDto.builder()
                .orderId(UUID.randomUUID().toString())
                .userId(UUID.randomUUID().toString())
                .paymentAmount(new BigDecimal("100.00"))
                .build();

        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.orderId").value(request.getOrderId()))
                .andExpect(jsonPath("$.userId").value(request.getUserId()))
                .andExpect(jsonPath("$.status").exists())
                .andExpect(jsonPath("$.paymentAmount").value(100.00));
    }

    @Test
    void createPayment_WithNullOrderId_ShouldReturn400() throws Exception {
        PaymentDto request = PaymentDto.builder()
                .userId(UUID.randomUUID().toString())
                .paymentAmount(new BigDecimal("100.00"))
                .build();

        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPayments_WithoutFilters_ShouldReturnPage() throws Exception {
        createTestPayment();

        mockMvc.perform(get("/payments")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getPayments_ByStatus_ShouldFilter() throws Exception {
        createTestPayment();

        mockMvc.perform(get("/payments")
                        .param("status", "SUCCESS"))
                .andExpect(status().isOk());
    }

    @Test
    void getPayments_ByUserId_ShouldFilter() throws Exception {
        String userId = UUID.randomUUID().toString();
        PaymentDto request = PaymentDto.builder()
                .orderId(UUID.randomUUID().toString())
                .userId(userId)
                .paymentAmount(new BigDecimal("100.00"))
                .build();

        mockMvc.perform(post("/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(get("/payments")
                        .param("userId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].userId").value(userId));
    }

    @Test
    void totalSumCurrentUser_ShouldReturnSum() throws Exception {
        String userId = UUID.randomUUID().toString();
        createTestPayment(userId, new BigDecimal("150.00"));
        createTestPayment(userId, new BigDecimal("50.00"));

        mockMvc.perform(get("/payments/sums/profile")
                        .param("userId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(200.00));
    }

    @Test
    void totalSumCurrentUser_WithoutUserId_ShouldReturn400() throws Exception {
        mockMvc.perform(get("/payments/sums/profile"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void totalSumAllUsers_ShouldReturnSum() throws Exception {
        createTestPayment(UUID.randomUUID().toString(), new BigDecimal("100.00"));
        createTestPayment(UUID.randomUUID().toString(), new BigDecimal("200.00"));

        mockMvc.perform(get("/payments/sums/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(300.00));
    }


    private void createTestPayment() throws Exception {
        createTestPayment(UUID.randomUUID().toString(), new BigDecimal("100.00"));
    }

    private void createTestPayment(String userId, BigDecimal amount) throws Exception {
        PaymentDto request = PaymentDto.builder()
                .orderId(UUID.randomUUID().toString())
                .userId(userId)
                .paymentAmount(amount)
                .build();

        mockMvc.perform(post("/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }
    private void insertPayment(String userId, BigDecimal amount, Instant timestamp) {
        Payment payment = Payment.builder()
                .id(UUID.randomUUID().toString())
                .orderId(UUID.randomUUID().toString())
                .userId(userId)
                .paymentAmount(new Decimal128(amount))
                .status(Status.SUCCESS)
                .timestamp(timestamp)
                .build();
        paymentRepository.save(payment);
    }
    @Test
    void totalSumForUser_WithDateRange_ShouldReturnCorrectSum() throws Exception {
        var userId = UUID.randomUUID().toString();

        insertPayment(userId, new BigDecimal("100.00"), Instant.parse("2024-01-15T10:00:00Z"));
        insertPayment(userId, new BigDecimal("50.00"), Instant.parse("2024-01-20T14:30:00Z"));
        insertPayment(userId, new BigDecimal("200.00"), Instant.parse("2024-02-15T10:00:00Z"));

        mockMvc.perform(get("/payments/sums/profile")
                        .param("userId", userId)
                        .param("startDate", "2024-01-01T00:00:00Z")
                        .param("endDate", "2024-01-31T23:59:59Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(150.00));
    }
}