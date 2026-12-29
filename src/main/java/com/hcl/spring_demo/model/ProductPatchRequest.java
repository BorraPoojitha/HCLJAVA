package com.hcl.spring_demo.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public class ProductPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "title cannot be blank")
    private String title;

    @DecimalMin(value = "0.0", message = "price must be nonnegative")
    private BigDecimal price;

    @Pattern(regexp = ".*\\S.*", message = "description cannot be blank")
    private String description;

    @Pattern(regexp = ".*\\S.*", message = "category cannot be blank")
    private String category;

    @Pattern(regexp = ".*\\S.*", message = "image cannot be blank")
    private String image;

    @Valid
    private ProductRating rating;

    @AssertTrue(message = "at least one product field must be provided")
    public boolean isAtLeastOneFieldPresent() {
        return title != null || price != null || description != null
                || category != null || image != null || rating != null;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public ProductRating getRating() { return rating; }
    public void setRating(ProductRating rating) { this.rating = rating; }
}