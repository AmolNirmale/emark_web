package com.mitech.domain;

import static com.mitech.domain.ProductDetailsTestSamples.*;
import static com.mitech.domain.StockDetailsTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mitech.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ProductDetailsTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ProductDetails.class);
        ProductDetails productDetails1 = getProductDetailsSample1();
        ProductDetails productDetails2 = new ProductDetails();
        assertThat(productDetails1).isNotEqualTo(productDetails2);

        productDetails2.setId(productDetails1.getId());
        assertThat(productDetails1).isEqualTo(productDetails2);

        productDetails2 = getProductDetailsSample2();
        assertThat(productDetails1).isNotEqualTo(productDetails2);
    }

    @Test
    void stockDetailsTest() {
        ProductDetails productDetails = getProductDetailsRandomSampleGenerator();
        StockDetails stockDetailsBack = getStockDetailsRandomSampleGenerator();

        productDetails.setStockDetails(stockDetailsBack);
        assertThat(productDetails.getStockDetails()).isEqualTo(stockDetailsBack);
        assertThat(stockDetailsBack.getProductDetails()).isEqualTo(productDetails);

        productDetails.stockDetails(null);
        assertThat(productDetails.getStockDetails()).isNull();
        assertThat(stockDetailsBack.getProductDetails()).isNull();
    }
}
