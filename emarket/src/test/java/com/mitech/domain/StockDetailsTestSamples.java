package com.mitech.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class StockDetailsTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static StockDetails getStockDetailsSample1() {
        return new StockDetails()
            .id(1L)
            .stockId(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .quanity("quanity1")
            .color("color1")
            .cashonly("cashonly1");
    }

    public static StockDetails getStockDetailsSample2() {
        return new StockDetails()
            .id(2L)
            .stockId(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .quanity("quanity2")
            .color("color2")
            .cashonly("cashonly2");
    }

    public static StockDetails getStockDetailsRandomSampleGenerator() {
        return new StockDetails()
            .id(longCount.incrementAndGet())
            .stockId(UUID.randomUUID())
            .quanity(UUID.randomUUID().toString())
            .color(UUID.randomUUID().toString())
            .cashonly(UUID.randomUUID().toString());
    }
}
