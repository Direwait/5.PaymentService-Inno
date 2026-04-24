package com.innowise.externalApiMock;

import com.innowise.payment.dao.enums.Status;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class RandomGeneratorService {

    private final Random random = new Random();

    public Status setRandomPaymentStatus() {
        int number = random.nextInt(100) + 1;
        return number % 2 == 0 ? Status.SUCCESS : Status.FAILED;
    }

}
