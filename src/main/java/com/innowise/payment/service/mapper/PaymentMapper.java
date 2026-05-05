package com.innowise.payment.service.mapper;

import com.innowise.payment.dao.model.Payment;
import com.innowise.payment.service.dto.PaymentDto;
import org.bson.types.Decimal128;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "paymentAmount", source = "paymentAmount", qualifiedByName = "toBigDecimal")
    PaymentDto modelToDto(Payment payment);

    @Mapping(target = "paymentAmount", source = "paymentAmount", qualifiedByName = "toDecimal128")
    Payment dtoToModel(PaymentDto paymentDto);

    @Named("toBigDecimal")
    default BigDecimal toBigDecimal(Decimal128 value) {
        return value != null ? value.bigDecimalValue() : null;
    }

    @Named("toDecimal128")
    default Decimal128 toDecimal128(BigDecimal value) {
        return value != null ? new Decimal128(value) : null;
    }


}
