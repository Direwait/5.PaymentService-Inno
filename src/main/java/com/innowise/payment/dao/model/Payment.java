package com.innowise.payment.dao.model;

import com.innowise.payment.dao.enums.Status;

import lombok.*;
import org.bson.types.Decimal128;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.time.Instant;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "payments")
public class Payment {

    @Id
    private String id;

    @Field(name = "order_id", targetType = FieldType.STRING)
    @Indexed
    private String orderId;

    @Field(name = "user_id", targetType = FieldType.STRING)
    @Indexed
    private String userId;

    @Field(name = "status")
    @Indexed
    private Status status;

    @Field(name = "timestamp")
    @Indexed
    private Instant timestamp;

    @Field(name = "payment_amount", targetType = FieldType.DECIMAL128)
    private Decimal128 paymentAmount;
}
