package com.hcl.spring_demo.model;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Embeddable
@JsonPropertyOrder({"rate", "count"})
public class ProductRating {

    @NotNull(message = "rating rate is required")
    @DecimalMin(value = "0.0", message = "rating rate must be at least 0")
    @DecimalMax(value = "5.0", message = "rating rate must not exceed 5")
    @Column(name = "rating_rate", nullable = false)
    private Double rate;

    @NotNull(message = "rating count is required")
    @Min(value = 0, message = "rating count must be nonnegative")
    @Column(name = "rating_count", nullable = false)
    private Integer count;

    public ProductRating() {
    }

    public ProductRating(Double rate, Integer count) {
        this.rate = rate;
        this.count = count;
    }

    public Double getRate() {
        return rate;
    }

    public void setRate(Double rate) {
        this.rate = rate;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}