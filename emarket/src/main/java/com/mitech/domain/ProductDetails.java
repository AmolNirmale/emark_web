package com.mitech.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A ProductDetails.
 */
@Entity
@Table(name = "product_details")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductDetails implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull
    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "id", length = 36, nullable = false, unique = true)
    private UUID id;

    @Column(name = "product_description")
    private String productDescription;

    @NotNull
    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "product_category")
    private String productCategory;

    @Column(name = "picture_available")
    private Boolean pictureAvailable;

    @Column(name = "product_price")
    private Double productPrice;

    @Column(name = "product_image")
    private String productImage;

    @Column(name = "stock_id")
    private String stockId;

    @JsonIgnoreProperties(value = { "productDetails" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "productDetails")
    private StockDetails stockDetails;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public ProductDetails id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getProductDescription() {
        return this.productDescription;
    }

    public ProductDetails productDescription(String productDescription) {
        this.setProductDescription(productDescription);
        return this;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public String getProductName() {
        return this.productName;
    }

    public ProductDetails productName(String productName) {
        this.setProductName(productName);
        return this;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductCategory() {
        return this.productCategory;
    }

    public ProductDetails productCategory(String productCategory) {
        this.setProductCategory(productCategory);
        return this;
    }

    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }

    public Boolean getPictureAvailable() {
        return this.pictureAvailable;
    }

    public ProductDetails pictureAvailable(Boolean pictureAvailable) {
        this.setPictureAvailable(pictureAvailable);
        return this;
    }

    public void setPictureAvailable(Boolean pictureAvailable) {
        this.pictureAvailable = pictureAvailable;
    }

    public Double getProductPrice() {
        return this.productPrice;
    }

    public ProductDetails productPrice(Double productPrice) {
        this.setProductPrice(productPrice);
        return this;
    }

    public void setProductPrice(Double productPrice) {
        this.productPrice = productPrice;
    }

    public String getProductImage() {
        return this.productImage;
    }

    public ProductDetails productImage(String productImage) {
        this.setProductImage(productImage);
        return this;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public String getStockId() {
        return this.stockId;
    }

    public ProductDetails stockId(String stockId) {
        this.setStockId(stockId);
        return this;
    }

    public void setStockId(String stockId) {
        this.stockId = stockId;
    }

    public StockDetails getStockDetails() {
        return this.stockDetails;
    }

    public void setStockDetails(StockDetails stockDetails) {
        if (this.stockDetails != null) {
            this.stockDetails.setProductDetails(null);
        }
        if (stockDetails != null) {
            stockDetails.setProductDetails(this);
        }
        this.stockDetails = stockDetails;
    }

    public ProductDetails stockDetails(StockDetails stockDetails) {
        this.setStockDetails(stockDetails);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProductDetails)) {
            return false;
        }
        return getId() != null && getId().equals(((ProductDetails) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductDetails{" +
            "id=" + getId() +
            ", productDescription='" + getProductDescription() + "'" +
            ", productName='" + getProductName() + "'" +
            ", productCategory='" + getProductCategory() + "'" +
            ", pictureAvailable='" + getPictureAvailable() + "'" +
            ", productPrice=" + getProductPrice() +
            ", productImage='" + getProductImage() + "'" +
            ", stockId='" + getStockId() + "'" +
            "}";
    }
}
