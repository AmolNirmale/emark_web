package com.mitech.web.rest;

import com.mitech.domain.StockDetails;
import com.mitech.repository.StockDetailsRepository;
import com.mitech.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mitech.domain.StockDetails}.
 */
@RestController
@RequestMapping("/api/stock-details")
@Transactional
public class StockDetailsResource {

    private static final Logger LOG = LoggerFactory.getLogger(StockDetailsResource.class);

    private static final String ENTITY_NAME = "emarketStockDetails";

    @Value("${jhipster.clientApp.name:emarket}")
    private String applicationName;

    private final StockDetailsRepository stockDetailsRepository;

    public StockDetailsResource(StockDetailsRepository stockDetailsRepository) {
        this.stockDetailsRepository = stockDetailsRepository;
    }

    /**
     * {@code POST  /stock-details} : Create a new stockDetails.
     *
     * @param stockDetails the stockDetails to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new stockDetails, or with status {@code 400 (Bad Request)} if the stockDetails has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<StockDetails> createStockDetails(@Valid @RequestBody StockDetails stockDetails) throws URISyntaxException {
        LOG.debug("REST request to save StockDetails : {}", stockDetails);
        if (stockDetails.getId() != null) {
            throw new BadRequestAlertException("A new stockDetails cannot already have an ID", ENTITY_NAME, "idexists");
        }
        stockDetails = stockDetailsRepository.save(stockDetails);
        return ResponseEntity.created(new URI("/api/stock-details/" + stockDetails.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, stockDetails.getId().toString()))
            .body(stockDetails);
    }

    /**
     * {@code PUT  /stock-details/:id} : Updates an existing stockDetails.
     *
     * @param id the id of the stockDetails to save.
     * @param stockDetails the stockDetails to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated stockDetails,
     * or with status {@code 400 (Bad Request)} if the stockDetails is not valid,
     * or with status {@code 500 (Internal Server Error)} if the stockDetails couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<StockDetails> updateStockDetails(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody StockDetails stockDetails
    ) throws URISyntaxException {
        LOG.debug("REST request to update StockDetails : {}, {}", id, stockDetails);
        if (stockDetails.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, stockDetails.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!stockDetailsRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        stockDetails = stockDetailsRepository.save(stockDetails);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, stockDetails.getId().toString()))
            .body(stockDetails);
    }

    /**
     * {@code PATCH  /stock-details/:id} : Partial updates given fields of an existing stockDetails, field will ignore if it is null
     *
     * @param id the id of the stockDetails to save.
     * @param stockDetails the stockDetails to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated stockDetails,
     * or with status {@code 400 (Bad Request)} if the stockDetails is not valid,
     * or with status {@code 404 (Not Found)} if the stockDetails is not found,
     * or with status {@code 500 (Internal Server Error)} if the stockDetails couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<StockDetails> partialUpdateStockDetails(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody StockDetails stockDetails
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update StockDetails partially : {}, {}", id, stockDetails);
        if (stockDetails.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, stockDetails.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!stockDetailsRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<StockDetails> result = stockDetailsRepository
            .findById(stockDetails.getId())
            .map(existingStockDetails -> {
                if (stockDetails.getStockId() != null) {
                    existingStockDetails.setStockId(stockDetails.getStockId());
                }
                if (stockDetails.getStockAvailable() != null) {
                    existingStockDetails.setStockAvailable(stockDetails.getStockAvailable());
                }
                if (stockDetails.getQuanity() != null) {
                    existingStockDetails.setQuanity(stockDetails.getQuanity());
                }
                if (stockDetails.getColor() != null) {
                    existingStockDetails.setColor(stockDetails.getColor());
                }
                if (stockDetails.getCashonly() != null) {
                    existingStockDetails.setCashonly(stockDetails.getCashonly());
                }

                return existingStockDetails;
            })
            .map(stockDetailsRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, stockDetails.getId().toString())
        );
    }

    /**
     * {@code GET  /stock-details} : get all the stockDetails.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of stockDetails in body.
     */
    @GetMapping("")
    public List<StockDetails> getAllStockDetails() {
        LOG.debug("REST request to get all StockDetails");
        return stockDetailsRepository.findAll();
    }

    /**
     * {@code GET  /stock-details/:id} : get the "id" stockDetails.
     *
     * @param id the id of the stockDetails to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the stockDetails, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<StockDetails> getStockDetails(@PathVariable("id") Long id) {
        LOG.debug("REST request to get StockDetails : {}", id);
        Optional<StockDetails> stockDetails = stockDetailsRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(stockDetails);
    }

    /**
     * {@code DELETE  /stock-details/:id} : delete the "id" stockDetails.
     *
     * @param id the id of the stockDetails to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStockDetails(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete StockDetails : {}", id);
        stockDetailsRepository.deleteById(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
