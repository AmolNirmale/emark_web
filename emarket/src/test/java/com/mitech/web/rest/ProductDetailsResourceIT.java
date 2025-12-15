package com.mitech.web.rest;

import static com.mitech.domain.ProductDetailsAsserts.*;
import static com.mitech.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mitech.IntegrationTest;
import com.mitech.domain.ProductDetails;
import com.mitech.repository.ProductDetailsRepository;
import jakarta.persistence.EntityManager;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link ProductDetailsResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ProductDetailsResourceIT {

    private static final String DEFAULT_PRODUCT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_PRODUCT_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_PRODUCT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_PRODUCT_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_PRODUCT_CATEGORY = "AAAAAAAAAA";
    private static final String UPDATED_PRODUCT_CATEGORY = "BBBBBBBBBB";

    private static final Boolean DEFAULT_PICTURE_AVAILABLE = false;
    private static final Boolean UPDATED_PICTURE_AVAILABLE = true;

    private static final Double DEFAULT_PRODUCT_PRICE = 1D;
    private static final Double UPDATED_PRODUCT_PRICE = 2D;

    private static final String DEFAULT_PRODUCT_IMAGE = "AAAAAAAAAA";
    private static final String UPDATED_PRODUCT_IMAGE = "BBBBBBBBBB";

    private static final String DEFAULT_STOCK_ID = "AAAAAAAAAA";
    private static final String UPDATED_STOCK_ID = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/product-details";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ProductDetailsRepository productDetailsRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restProductDetailsMockMvc;

    private ProductDetails productDetails;

    private ProductDetails insertedProductDetails;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductDetails createEntity() {
        return new ProductDetails()
            .productDescription(DEFAULT_PRODUCT_DESCRIPTION)
            .productName(DEFAULT_PRODUCT_NAME)
            .productCategory(DEFAULT_PRODUCT_CATEGORY)
            .pictureAvailable(DEFAULT_PICTURE_AVAILABLE)
            .productPrice(DEFAULT_PRODUCT_PRICE)
            .productImage(DEFAULT_PRODUCT_IMAGE)
            .stockId(DEFAULT_STOCK_ID);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ProductDetails createUpdatedEntity() {
        return new ProductDetails()
            .productDescription(UPDATED_PRODUCT_DESCRIPTION)
            .productName(UPDATED_PRODUCT_NAME)
            .productCategory(UPDATED_PRODUCT_CATEGORY)
            .pictureAvailable(UPDATED_PICTURE_AVAILABLE)
            .productPrice(UPDATED_PRODUCT_PRICE)
            .productImage(UPDATED_PRODUCT_IMAGE)
            .stockId(UPDATED_STOCK_ID);
    }

    @BeforeEach
    void initTest() {
        productDetails = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedProductDetails != null) {
            productDetailsRepository.delete(insertedProductDetails);
            insertedProductDetails = null;
        }
    }

    @Test
    @Transactional
    void createProductDetails() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ProductDetails
        var returnedProductDetails = om.readValue(
            restProductDetailsMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDetails)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ProductDetails.class
        );

        // Validate the ProductDetails in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertProductDetailsUpdatableFieldsEquals(returnedProductDetails, getPersistedProductDetails(returnedProductDetails));

        insertedProductDetails = returnedProductDetails;
    }

    @Test
    @Transactional
    void createProductDetailsWithExistingId() throws Exception {
        // Create the ProductDetails with an existing ID
        insertedProductDetails = productDetailsRepository.saveAndFlush(productDetails);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restProductDetailsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDetails)))
            .andExpect(status().isBadRequest());

        // Validate the ProductDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkProductNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        productDetails.setProductName(null);

        // Create the ProductDetails, which fails.

        restProductDetailsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDetails)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllProductDetails() throws Exception {
        // Initialize the database
        insertedProductDetails = productDetailsRepository.saveAndFlush(productDetails);

        // Get all the productDetailsList
        restProductDetailsMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(productDetails.getId().toString())))
            .andExpect(jsonPath("$.[*].productDescription").value(hasItem(DEFAULT_PRODUCT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].productName").value(hasItem(DEFAULT_PRODUCT_NAME)))
            .andExpect(jsonPath("$.[*].productCategory").value(hasItem(DEFAULT_PRODUCT_CATEGORY)))
            .andExpect(jsonPath("$.[*].pictureAvailable").value(hasItem(DEFAULT_PICTURE_AVAILABLE)))
            .andExpect(jsonPath("$.[*].productPrice").value(hasItem(DEFAULT_PRODUCT_PRICE)))
            .andExpect(jsonPath("$.[*].productImage").value(hasItem(DEFAULT_PRODUCT_IMAGE)))
            .andExpect(jsonPath("$.[*].stockId").value(hasItem(DEFAULT_STOCK_ID)));
    }

    @Test
    @Transactional
    void getProductDetails() throws Exception {
        // Initialize the database
        insertedProductDetails = productDetailsRepository.saveAndFlush(productDetails);

        // Get the productDetails
        restProductDetailsMockMvc
            .perform(get(ENTITY_API_URL_ID, productDetails.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(productDetails.getId().toString()))
            .andExpect(jsonPath("$.productDescription").value(DEFAULT_PRODUCT_DESCRIPTION))
            .andExpect(jsonPath("$.productName").value(DEFAULT_PRODUCT_NAME))
            .andExpect(jsonPath("$.productCategory").value(DEFAULT_PRODUCT_CATEGORY))
            .andExpect(jsonPath("$.pictureAvailable").value(DEFAULT_PICTURE_AVAILABLE))
            .andExpect(jsonPath("$.productPrice").value(DEFAULT_PRODUCT_PRICE))
            .andExpect(jsonPath("$.productImage").value(DEFAULT_PRODUCT_IMAGE))
            .andExpect(jsonPath("$.stockId").value(DEFAULT_STOCK_ID));
    }

    @Test
    @Transactional
    void getNonExistingProductDetails() throws Exception {
        // Get the productDetails
        restProductDetailsMockMvc.perform(get(ENTITY_API_URL_ID, UUID.randomUUID().toString())).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProductDetails() throws Exception {
        // Initialize the database
        insertedProductDetails = productDetailsRepository.saveAndFlush(productDetails);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the productDetails
        ProductDetails updatedProductDetails = productDetailsRepository.findById(productDetails.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedProductDetails are not directly saved in db
        em.detach(updatedProductDetails);
        updatedProductDetails
            .productDescription(UPDATED_PRODUCT_DESCRIPTION)
            .productName(UPDATED_PRODUCT_NAME)
            .productCategory(UPDATED_PRODUCT_CATEGORY)
            .pictureAvailable(UPDATED_PICTURE_AVAILABLE)
            .productPrice(UPDATED_PRODUCT_PRICE)
            .productImage(UPDATED_PRODUCT_IMAGE)
            .stockId(UPDATED_STOCK_ID);

        restProductDetailsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedProductDetails.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedProductDetails))
            )
            .andExpect(status().isOk());

        // Validate the ProductDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedProductDetailsToMatchAllProperties(updatedProductDetails);
    }

    @Test
    @Transactional
    void putNonExistingProductDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        productDetails.setId(UUID.randomUUID());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductDetailsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productDetails.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(productDetails))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchProductDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        productDetails.setId(UUID.randomUUID());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductDetailsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(productDetails))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProductDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        productDetails.setId(UUID.randomUUID());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductDetailsMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDetails)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateProductDetailsWithPatch() throws Exception {
        // Initialize the database
        insertedProductDetails = productDetailsRepository.saveAndFlush(productDetails);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the productDetails using partial update
        ProductDetails partialUpdatedProductDetails = new ProductDetails();
        partialUpdatedProductDetails.setId(productDetails.getId());

        partialUpdatedProductDetails
            .pictureAvailable(UPDATED_PICTURE_AVAILABLE)
            .productPrice(UPDATED_PRODUCT_PRICE)
            .stockId(UPDATED_STOCK_ID);

        restProductDetailsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductDetails.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedProductDetails))
            )
            .andExpect(status().isOk());

        // Validate the ProductDetails in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProductDetailsUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedProductDetails, productDetails),
            getPersistedProductDetails(productDetails)
        );
    }

    @Test
    @Transactional
    void fullUpdateProductDetailsWithPatch() throws Exception {
        // Initialize the database
        insertedProductDetails = productDetailsRepository.saveAndFlush(productDetails);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the productDetails using partial update
        ProductDetails partialUpdatedProductDetails = new ProductDetails();
        partialUpdatedProductDetails.setId(productDetails.getId());

        partialUpdatedProductDetails
            .productDescription(UPDATED_PRODUCT_DESCRIPTION)
            .productName(UPDATED_PRODUCT_NAME)
            .productCategory(UPDATED_PRODUCT_CATEGORY)
            .pictureAvailable(UPDATED_PICTURE_AVAILABLE)
            .productPrice(UPDATED_PRODUCT_PRICE)
            .productImage(UPDATED_PRODUCT_IMAGE)
            .stockId(UPDATED_STOCK_ID);

        restProductDetailsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProductDetails.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedProductDetails))
            )
            .andExpect(status().isOk());

        // Validate the ProductDetails in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProductDetailsUpdatableFieldsEquals(partialUpdatedProductDetails, getPersistedProductDetails(partialUpdatedProductDetails));
    }

    @Test
    @Transactional
    void patchNonExistingProductDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        productDetails.setId(UUID.randomUUID());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductDetailsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, productDetails.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(productDetails))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProductDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        productDetails.setId(UUID.randomUUID());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductDetailsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, UUID.randomUUID())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(productDetails))
            )
            .andExpect(status().isBadRequest());

        // Validate the ProductDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProductDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        productDetails.setId(UUID.randomUUID());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductDetailsMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(productDetails)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ProductDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteProductDetails() throws Exception {
        // Initialize the database
        insertedProductDetails = productDetailsRepository.saveAndFlush(productDetails);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the productDetails
        restProductDetailsMockMvc
            .perform(delete(ENTITY_API_URL_ID, productDetails.getId().toString()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return productDetailsRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected ProductDetails getPersistedProductDetails(ProductDetails productDetails) {
        return productDetailsRepository.findById(productDetails.getId()).orElseThrow();
    }

    protected void assertPersistedProductDetailsToMatchAllProperties(ProductDetails expectedProductDetails) {
        assertProductDetailsAllPropertiesEquals(expectedProductDetails, getPersistedProductDetails(expectedProductDetails));
    }

    protected void assertPersistedProductDetailsToMatchUpdatableProperties(ProductDetails expectedProductDetails) {
        assertProductDetailsAllUpdatablePropertiesEquals(expectedProductDetails, getPersistedProductDetails(expectedProductDetails));
    }
}
