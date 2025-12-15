package com.mitech.web.rest;

import static com.mitech.domain.StockDetailsAsserts.*;
import static com.mitech.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mitech.IntegrationTest;
import com.mitech.domain.StockDetails;
import com.mitech.repository.StockDetailsRepository;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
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
 * Integration tests for the {@link StockDetailsResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class StockDetailsResourceIT {

    private static final UUID DEFAULT_STOCK_ID = UUID.randomUUID();
    private static final UUID UPDATED_STOCK_ID = UUID.randomUUID();

    private static final Boolean DEFAULT_STOCK_AVAILABLE = false;
    private static final Boolean UPDATED_STOCK_AVAILABLE = true;

    private static final String DEFAULT_QUANITY = "AAAAAAAAAA";
    private static final String UPDATED_QUANITY = "BBBBBBBBBB";

    private static final String DEFAULT_COLOR = "AAAAAAAAAA";
    private static final String UPDATED_COLOR = "BBBBBBBBBB";

    private static final String DEFAULT_CASHONLY = "AAAAAAAAAA";
    private static final String UPDATED_CASHONLY = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/stock-details";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private StockDetailsRepository stockDetailsRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restStockDetailsMockMvc;

    private StockDetails stockDetails;

    private StockDetails insertedStockDetails;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StockDetails createEntity() {
        return new StockDetails()
            .stockId(DEFAULT_STOCK_ID)
            .stockAvailable(DEFAULT_STOCK_AVAILABLE)
            .quanity(DEFAULT_QUANITY)
            .color(DEFAULT_COLOR)
            .cashonly(DEFAULT_CASHONLY);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StockDetails createUpdatedEntity() {
        return new StockDetails()
            .stockId(UPDATED_STOCK_ID)
            .stockAvailable(UPDATED_STOCK_AVAILABLE)
            .quanity(UPDATED_QUANITY)
            .color(UPDATED_COLOR)
            .cashonly(UPDATED_CASHONLY);
    }

    @BeforeEach
    void initTest() {
        stockDetails = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedStockDetails != null) {
            stockDetailsRepository.delete(insertedStockDetails);
            insertedStockDetails = null;
        }
    }

    @Test
    @Transactional
    void createStockDetails() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the StockDetails
        var returnedStockDetails = om.readValue(
            restStockDetailsMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(stockDetails)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            StockDetails.class
        );

        // Validate the StockDetails in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertStockDetailsUpdatableFieldsEquals(returnedStockDetails, getPersistedStockDetails(returnedStockDetails));

        insertedStockDetails = returnedStockDetails;
    }

    @Test
    @Transactional
    void createStockDetailsWithExistingId() throws Exception {
        // Create the StockDetails with an existing ID
        stockDetails.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restStockDetailsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(stockDetails)))
            .andExpect(status().isBadRequest());

        // Validate the StockDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkStockIdIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        stockDetails.setStockId(null);

        // Create the StockDetails, which fails.

        restStockDetailsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(stockDetails)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllStockDetails() throws Exception {
        // Initialize the database
        insertedStockDetails = stockDetailsRepository.saveAndFlush(stockDetails);

        // Get all the stockDetailsList
        restStockDetailsMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(stockDetails.getId().intValue())))
            .andExpect(jsonPath("$.[*].stockId").value(hasItem(DEFAULT_STOCK_ID.toString())))
            .andExpect(jsonPath("$.[*].stockAvailable").value(hasItem(DEFAULT_STOCK_AVAILABLE)))
            .andExpect(jsonPath("$.[*].quanity").value(hasItem(DEFAULT_QUANITY)))
            .andExpect(jsonPath("$.[*].color").value(hasItem(DEFAULT_COLOR)))
            .andExpect(jsonPath("$.[*].cashonly").value(hasItem(DEFAULT_CASHONLY)));
    }

    @Test
    @Transactional
    void getStockDetails() throws Exception {
        // Initialize the database
        insertedStockDetails = stockDetailsRepository.saveAndFlush(stockDetails);

        // Get the stockDetails
        restStockDetailsMockMvc
            .perform(get(ENTITY_API_URL_ID, stockDetails.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(stockDetails.getId().intValue()))
            .andExpect(jsonPath("$.stockId").value(DEFAULT_STOCK_ID.toString()))
            .andExpect(jsonPath("$.stockAvailable").value(DEFAULT_STOCK_AVAILABLE))
            .andExpect(jsonPath("$.quanity").value(DEFAULT_QUANITY))
            .andExpect(jsonPath("$.color").value(DEFAULT_COLOR))
            .andExpect(jsonPath("$.cashonly").value(DEFAULT_CASHONLY));
    }

    @Test
    @Transactional
    void getNonExistingStockDetails() throws Exception {
        // Get the stockDetails
        restStockDetailsMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingStockDetails() throws Exception {
        // Initialize the database
        insertedStockDetails = stockDetailsRepository.saveAndFlush(stockDetails);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the stockDetails
        StockDetails updatedStockDetails = stockDetailsRepository.findById(stockDetails.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedStockDetails are not directly saved in db
        em.detach(updatedStockDetails);
        updatedStockDetails
            .stockId(UPDATED_STOCK_ID)
            .stockAvailable(UPDATED_STOCK_AVAILABLE)
            .quanity(UPDATED_QUANITY)
            .color(UPDATED_COLOR)
            .cashonly(UPDATED_CASHONLY);

        restStockDetailsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedStockDetails.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedStockDetails))
            )
            .andExpect(status().isOk());

        // Validate the StockDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedStockDetailsToMatchAllProperties(updatedStockDetails);
    }

    @Test
    @Transactional
    void putNonExistingStockDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        stockDetails.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStockDetailsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, stockDetails.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(stockDetails))
            )
            .andExpect(status().isBadRequest());

        // Validate the StockDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchStockDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        stockDetails.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStockDetailsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(stockDetails))
            )
            .andExpect(status().isBadRequest());

        // Validate the StockDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamStockDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        stockDetails.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStockDetailsMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(stockDetails)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the StockDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateStockDetailsWithPatch() throws Exception {
        // Initialize the database
        insertedStockDetails = stockDetailsRepository.saveAndFlush(stockDetails);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the stockDetails using partial update
        StockDetails partialUpdatedStockDetails = new StockDetails();
        partialUpdatedStockDetails.setId(stockDetails.getId());

        partialUpdatedStockDetails.stockId(UPDATED_STOCK_ID).quanity(UPDATED_QUANITY);

        restStockDetailsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStockDetails.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStockDetails))
            )
            .andExpect(status().isOk());

        // Validate the StockDetails in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStockDetailsUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedStockDetails, stockDetails),
            getPersistedStockDetails(stockDetails)
        );
    }

    @Test
    @Transactional
    void fullUpdateStockDetailsWithPatch() throws Exception {
        // Initialize the database
        insertedStockDetails = stockDetailsRepository.saveAndFlush(stockDetails);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the stockDetails using partial update
        StockDetails partialUpdatedStockDetails = new StockDetails();
        partialUpdatedStockDetails.setId(stockDetails.getId());

        partialUpdatedStockDetails
            .stockId(UPDATED_STOCK_ID)
            .stockAvailable(UPDATED_STOCK_AVAILABLE)
            .quanity(UPDATED_QUANITY)
            .color(UPDATED_COLOR)
            .cashonly(UPDATED_CASHONLY);

        restStockDetailsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStockDetails.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStockDetails))
            )
            .andExpect(status().isOk());

        // Validate the StockDetails in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStockDetailsUpdatableFieldsEquals(partialUpdatedStockDetails, getPersistedStockDetails(partialUpdatedStockDetails));
    }

    @Test
    @Transactional
    void patchNonExistingStockDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        stockDetails.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStockDetailsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, stockDetails.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(stockDetails))
            )
            .andExpect(status().isBadRequest());

        // Validate the StockDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchStockDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        stockDetails.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStockDetailsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(stockDetails))
            )
            .andExpect(status().isBadRequest());

        // Validate the StockDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamStockDetails() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        stockDetails.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStockDetailsMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(stockDetails)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the StockDetails in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteStockDetails() throws Exception {
        // Initialize the database
        insertedStockDetails = stockDetailsRepository.saveAndFlush(stockDetails);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the stockDetails
        restStockDetailsMockMvc
            .perform(delete(ENTITY_API_URL_ID, stockDetails.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return stockDetailsRepository.count();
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

    protected StockDetails getPersistedStockDetails(StockDetails stockDetails) {
        return stockDetailsRepository.findById(stockDetails.getId()).orElseThrow();
    }

    protected void assertPersistedStockDetailsToMatchAllProperties(StockDetails expectedStockDetails) {
        assertStockDetailsAllPropertiesEquals(expectedStockDetails, getPersistedStockDetails(expectedStockDetails));
    }

    protected void assertPersistedStockDetailsToMatchUpdatableProperties(StockDetails expectedStockDetails) {
        assertStockDetailsAllUpdatablePropertiesEquals(expectedStockDetails, getPersistedStockDetails(expectedStockDetails));
    }
}
