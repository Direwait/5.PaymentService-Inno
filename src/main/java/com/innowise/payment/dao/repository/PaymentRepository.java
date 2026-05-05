package com.innowise.payment.dao.repository;

import com.innowise.payment.dao.enums.Status;
import com.innowise.payment.dao.model.Payment;
import org.bson.types.Decimal128;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.Instant;

@Repository
public interface PaymentRepository extends MongoRepository<Payment, String> {

    Page<Payment> findAllByOrderId(String orderId, Pageable pageable);

    Page<Payment> findAllByUserId(String userId, Pageable pageable);

    Page<Payment> findAllByStatus(Status status, Pageable pageable);

    @Query("{ $or: [ { 'user_id': ?0 }, { 'order_id': ?1 }, { 'status': ?2 } ] }")
    Page<Payment> findWithFilter(String userId, String orderId, Status status, Pageable pageable);

    @Aggregation(pipeline = {
            "{ $match: { 'user_id': ?0, 'timestamp': { $gte: ?1, $lte: ?2 } } }",
            "{ $group: { _id: null, total: { $sum: '$payment_amount' } } }"
    })
    Decimal128 sumAmountByUserIdAndDateRange(String userId, Instant startDate, Instant endDate);


    @Aggregation(pipeline = {
            "{ $match: { 'timestamp': { $gte: ?0, $lte: ?1 } } }",
            "{ $group: { _id: null, total: { $sum: '$payment_amount' } } }"
    })
    Decimal128 sumAllUsersByDateRange(Instant startDate, Instant endDate);
}
