package com.mitech.domain;

import java.util.UUID;

public class ProductDetailsTestSamples {

    public static ProductDetails getProductDetailsSample1() {
        return new ProductDetails()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .productDescription("productDescription1")
            .productName("productName1")
            .productCategory("productCategory1")
            .productImage("productImage1")
            .stockId("stockId1");
    }

    public static ProductDetails getProductDetailsSample2() {
        return new ProductDetails()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .productDescription("productDescription2")
            .productName("productName2")
            .productCategory("productCategory2")
            .productImage("productImage2")
            .stockId("stockId2");
    }

    public static ProductDetails getProductDetailsRandomSampleGenerator() {
        return new ProductDetails()
            .id(UUID.randomUUID())
            .productDescription(UUID.randomUUID().toString())
            .productName(UUID.randomUUID().toString())
            .productCategory(UUID.randomUUID().toString())
            .productImage(UUID.randomUUID().toString())
            .stockId(UUID.randomUUID().toString());
    }
}
