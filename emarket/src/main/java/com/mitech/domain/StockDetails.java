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
 * A StockDetails.
 */
@Entity
@Table(name = "stock_details")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class StockDetails implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "stock_id", length = 36, nullable = false, unique = true)
    private UUID stockId;

    @Column(name = "stock_available")
    private Boolean stockAvailable;

    @Column(name = "quanity")
    private String quanity;

    @Column(name = "color")
    private String color;

    @Column(name = "cashonly")
    private String cashonly;

    @JsonIgnoreProperties(value = { "stockDetails" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private ProductDetails productDetails;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public StockDetails id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getStockId() {
        return this.stockId;
    }

    public StockDetails stockId(UUID stockId) {
        this.setStockId(stockId);
        return this;
    }

    public void setStockId(UUID stockId) {
        this.stockId = stockId;
    }

    public Boolean getStockAvailable() {
        return this.stockAvailable;
    }

    public StockDetails stockAvailable(Boolean stockAvailable) {
        this.setStockAvailable(stockAvailable);
        return this;
    }

    public void setStockAvailable(Boolean stockAvailable) {
        this.stockAvailable = stockAvailable;
    }

    public String getQuanity() {
        return this.quanity;
    }

    public StockDetails quanity(String quanity) {
        this.setQuanity(quanity);
        return this;
    }

    public void setQuanity(String quanity) {
        this.quanity = quanity;
    }

    public String getColor() {
        return this.color;
    }

    public StockDetails color(String color) {
        this.setColor(color);
        return this;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getCashonly() {
        return this.cashonly;
    }

    public StockDetails cashonly(String cashonly) {
        this.setCashonly(cashonly);
        return this;
    }

    public void setCashonly(String cashonly) {
        this.cashonly = cashonly;
    }

    public ProductDetails getProductDetails() {
        return this.productDetails;
    }

    public void setProductDetails(ProductDetails productDetails) {
        this.productDetails = productDetails;
    }

    public StockDetails productDetails(ProductDetails productDetails) {
        this.setProductDetails(productDetails);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StockDetails)) {
            return false;
        }
        return getId() != null && getId().equals(((StockDetails) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "StockDetails{" +
            "id=" + getId() +
            ", stockId='" + getStockId() + "'" +
            ", stockAvailable='" + getStockAvailable() + "'" +
            ", quanity='" + getQuanity() + "'" +
            ", color='" + getColor() + "'" +
            ", cashonly='" + getCashonly() + "'" +
            "}";
    }
}
