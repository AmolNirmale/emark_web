package com.mitech.web.rest;

import com.mitech.domain.ProductDetails;
import com.mitech.repository.ProductDetailsRepository;
import com.mitech.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mitech.domain.ProductDetails}.
 */
@RestController
@RequestMapping("/api/product-details")
@Transactional
public class ProductDetailsResource {

    private static final Logger LOG = LoggerFactory.getLogger(ProductDetailsResource.class);

    private static final String ENTITY_NAME = "emarketProductDetails";

    @Value("${jhipster.clientApp.name:emarket}")
    private String applicationName;

    private final ProductDetailsRepository productDetailsRepository;

    public ProductDetailsResource(ProductDetailsRepository productDetailsRepository) {
        this.productDetailsRepository = productDetailsRepository;
    }

    /**
     * {@code POST  /product-details} : Create a new productDetails.
     *
     * @param productDetails the productDetails to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new productDetails, or with status {@code 400 (Bad Request)} if the productDetails has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ProductDetails> createProductDetails(@Valid @RequestBody ProductDetails productDetails)
        throws URISyntaxException {
        LOG.debug("REST request to save ProductDetails : {}", productDetails);
        if (productDetails.getId() != null) {
            throw new BadRequestAlertException("A new productDetails cannot already have an ID", ENTITY_NAME, "idexists");
        }
        productDetails = productDetailsRepository.save(productDetails);
        return ResponseEntity.created(new URI("/api/product-details/" + productDetails.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, productDetails.getId().toString()))
            .body(productDetails);
    }

    /**
     * {@code PUT  /product-details/:id} : Updates an existing productDetails.
     *
     * @param id the id of the productDetails to save.
     * @param productDetails the productDetails to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated productDetails,
     * or with status {@code 400 (Bad Request)} if the productDetails is not valid,
     * or with status {@code 500 (Internal Server Error)} if the productDetails couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductDetails> updateProductDetails(
        @PathVariable(value = "id", required = false) final UUID id,
        @Valid @RequestBody ProductDetails productDetails
    ) throws URISyntaxException {
        LOG.debug("REST request to update ProductDetails : {}, {}", id, productDetails);
        if (productDetails.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, productDetails.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!productDetailsRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        productDetails = productDetailsRepository.save(productDetails);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, productDetails.getId().toString()))
            .body(productDetails);
    }

    /**
     * {@code PATCH  /product-details/:id} : Partial updates given fields of an existing productDetails, field will ignore if it is null
     *
     * @param id the id of the productDetails to save.
     * @param productDetails the productDetails to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated productDetails,
     * or with status {@code 400 (Bad Request)} if the productDetails is not valid,
     * or with status {@code 404 (Not Found)} if the productDetails is not found,
     * or with status {@code 500 (Internal Server Error)} if the productDetails couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ProductDetails> partialUpdateProductDetails(
        @PathVariable(value = "id", required = false) final UUID id,
        @NotNull @RequestBody ProductDetails productDetails
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ProductDetails partially : {}, {}", id, productDetails);
        if (productDetails.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, productDetails.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!productDetailsRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ProductDetails> result = productDetailsRepository
            .findById(productDetails.getId())
            .map(existingProductDetails -> {
                if (productDetails.getProductDescription() != null) {
                    existingProductDetails.setProductDescription(productDetails.getProductDescription());
                }
                if (productDetails.getProductName() != null) {
                    existingProductDetails.setProductName(productDetails.getProductName());
                }
                if (productDetails.getProductCategory() != null) {
                    existingProductDetails.setProductCategory(productDetails.getProductCategory());
                }
                if (productDetails.getPictureAvailable() != null) {
                    existingProductDetails.setPictureAvailable(productDetails.getPictureAvailable());
                }
                if (productDetails.getProductPrice() != null) {
                    existingProductDetails.setProductPrice(productDetails.getProductPrice());
                }
                if (productDetails.getProductImage() != null) {
                    existingProductDetails.setProductImage(productDetails.getProductImage());
                }
                if (productDetails.getStockId() != null) {
                    existingProductDetails.setStockId(productDetails.getStockId());
                }

                return existingProductDetails;
            })
            .map(productDetailsRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, productDetails.getId().toString())
        );
    }

    /**
     * {@code GET  /product-details} : get all the productDetails.
     *
     * @param filter the filter of the request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of productDetails in body.
     */
    @GetMapping("")
    public List<ProductDetails> getAllProductDetails(@RequestParam(name = "filter", required = false) String filter) {
        if ("stockdetails-is-null".equals(filter)) {
            LOG.debug("REST request to get all ProductDetailss where stockDetails is null");
            return StreamSupport.stream(productDetailsRepository.findAll().spliterator(), false)
                .filter(productDetails -> productDetails.getStockDetails() == null)
                .toList();
        }
        LOG.debug("REST request to get all ProductDetails");
        return productDetailsRepository.findAll();
    }

    /**
     * {@code GET  /product-details/:id} : get the "id" productDetails.
     *
     * @param id the id of the productDetails to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the productDetails, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDetails> getProductDetails(@PathVariable("id") UUID id) {
        LOG.debug("REST request to get ProductDetails : {}", id);
        Optional<ProductDetails> productDetails = productDetailsRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(productDetails);
    }

    /**
     * {@code DELETE  /product-details/:id} : delete the "id" productDetails.
     *
     * @param id the id of the productDetails to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProductDetails(@PathVariable("id") UUID id) {
        LOG.debug("REST request to delete ProductDetails : {}", id);
        productDetailsRepository.deleteById(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
