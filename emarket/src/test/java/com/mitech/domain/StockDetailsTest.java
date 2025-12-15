package com.mitech.domain;

import static com.mitech.domain.ProductDetailsTestSamples.*;
import static com.mitech.domain.StockDetailsTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mitech.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class StockDetailsTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(StockDetails.class);
        StockDetails stockDetails1 = getStockDetailsSample1();
        StockDetails stockDetails2 = new StockDetails();
        assertThat(stockDetails1).isNotEqualTo(stockDetails2);

        stockDetails2.setId(stockDetails1.getId());
        assertThat(stockDetails1).isEqualTo(stockDetails2);

        stockDetails2 = getStockDetailsSample2();
        assertThat(stockDetails1).isNotEqualTo(stockDetails2);
    }

    @Test
    void productDetailsTest() {
        StockDetails stockDetails = getStockDetailsRandomSampleGenerator();
        ProductDetails productDetailsBack = getProductDetailsRandomSampleGenerator();

        stockDetails.setProductDetails(productDetailsBack);
        assertThat(stockDetails.getProductDetails()).isEqualTo(productDetailsBack);

        stockDetails.productDetails(null);
        assertThat(stockDetails.getProductDetails()).isNull();
    }
}
