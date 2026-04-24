package com.innowise.payment.service;

import com.innowise.externalApiMock.RandomGeneratorService;
import com.innowise.payment.dao.enums.EventType;
import com.innowise.payment.dao.enums.Status;
import com.innowise.payment.dao.model.Payment;
import com.innowise.payment.dao.repository.PaymentRepository;
import com.innowise.payment.exceptions.NoDataAboutPaymentException;
import com.innowise.payment.service.dto.PaymentDto;
import com.innowise.payment.service.dto.action.ActionPaymentInfo;
import com.innowise.payment.service.mapper.PaymentMapper;
import com.innowise.payment.service.util.DefaultRangeDateUtil;
import lombok.RequiredArgsConstructor;
import org.bson.types.Decimal128;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final String TOPIC_NAME = "update-status";

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;

    private final RandomGeneratorService randomGeneratorService;

    @Transactional
    @Override
    public PaymentDto createPayment(PaymentDto paymentDto) {
        Payment payment = paymentMapper.dtoToModel(paymentDto);

        payment.setTimestamp(Instant.now());
        payment.setStatus(randomGeneratorService.setRandomPaymentStatus());

        Payment save = paymentRepository.save(payment);
        PaymentDto dto = paymentMapper.modelToDto(save);
        sendPaymentEvent(dto);

        return paymentMapper.modelToDto(save);
    }

    private void sendPaymentEvent(PaymentDto paymentDto) {
        ActionPaymentInfo actionPaymentInfo = new ActionPaymentInfo(
                EventType.CREATED,
                paymentDto.getId(),
                paymentDto.getOrderId(),
                paymentDto.getUserId(),
                paymentDto.getStatus(),
                paymentDto.getPaymentAmount()
        );
        kafkaTemplate.send(TOPIC_NAME, actionPaymentInfo);
    }


    @Override
    public Page<PaymentDto> getPaymentsByUserIdOrIdOrderIdOrStatus(
            String userId,
            String orderId,
            Status status,
            Pageable pageable
    ) {
        Page<Payment> pageOfPayment = (userId==null && orderId==null && status==null) ?
                paymentRepository.findAll(pageable) :
                paymentRepository.findWithFilter(userId, orderId, status, pageable);

        return pageOfPayment.map(paymentMapper::modelToDto);
    }


    @Override
    public BigDecimal totalSumCurrentUserWithDateRange(String userId, Instant startDate, Instant endDate) {
        Decimal128 result = paymentRepository.sumAmountByUserIdAndDateRange(
                userId,
                DefaultRangeDateUtil.startOrDefault(startDate),
                DefaultRangeDateUtil.endOrDefault(endDate)
        );
        if (result == null) {
            throw new NoDataAboutPaymentException("No payments found for the given period");
        }
        return result.bigDecimalValue();
    }

    @Override
    public BigDecimal totalSumFromAllUsersWithDateRange(Instant startDate, Instant endDate) {
        Decimal128 result = paymentRepository.sumAllUsersByDateRange(
                DefaultRangeDateUtil.startOrDefault(startDate),
                DefaultRangeDateUtil.endOrDefault(endDate)
        );
        if (result == null) {
            throw new NoDataAboutPaymentException("No payments found for the given period");
        }
        return result.bigDecimalValue();
    }
}
