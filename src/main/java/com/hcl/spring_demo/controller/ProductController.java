package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.exception.ProductNotFoundException;
import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.model.ProductPatchRequest;
import com.hcl.spring_demo.repository.ProductRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @GetMapping("/pagination")
    public Page<Product> getProductsPage(
            @Min(value = 0, message = "page must be zero or greater")
            @RequestParam(defaultValue = "0") int page,
            @Min(value = 1, message = "size must be at least 1")
            @RequestParam(defaultValue = "10") int size) {
        return productRepository.findAll(PageRequest.of(page, size, Sort.by("id")));
    }

    @GetMapping("/{id}")
    public Product getProductById(
            @Positive(message = "id must be positive") @PathVariable Integer id) {
        return findProduct(id);
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        product.setId(null);
        Product saved = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public Product updateProduct(
            @Positive(message = "id must be positive") @PathVariable Integer id,
            @Valid @RequestBody Product replacement) {
        Product existing = findProduct(id);
        existing.setTitle(replacement.getTitle());
        existing.setPrice(replacement.getPrice());
        existing.setDescription(replacement.getDescription());
        existing.setCategory(replacement.getCategory());
        existing.setImage(replacement.getImage());
        existing.setRating(replacement.getRating());
        return productRepository.save(existing);
    }

    @PatchMapping("/{id}")
    public Product patchProduct(
            @Positive(message = "id must be positive") @PathVariable Integer id,
            @Valid @RequestBody ProductPatchRequest patch) {
        Product existing = findProduct(id);
        if (patch.getTitle() != null) existing.setTitle(patch.getTitle());
        if (patch.getPrice() != null) existing.setPrice(patch.getPrice());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getCategory() != null) existing.setCategory(patch.getCategory());
        if (patch.getImage() != null) existing.setImage(patch.getImage());
        if (patch.getRating() != null) existing.setRating(patch.getRating());
        return productRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Product> deleteProduct(
            @Positive(message = "id must be positive") @PathVariable Integer id) {
        Product existing = findProduct(id);
        productRepository.delete(existing);
        return ResponseEntity.ok(existing);
    }

    @GetMapping("/search")
    public List<Product> searchByTitle(@RequestParam String title) {
        return productRepository.findByTitle(title);
    }

    @GetMapping("/search/contains")
    public List<Product> searchTitleContaining(@RequestParam String title) {
        return productRepository.findByTitleContainingIgnoreCase(title);
    }

    @GetMapping("/category/{category}")
    public List<Product> findByCategory(@PathVariable String category) {
        return productRepository.findByCategoryIgnoreCase(category);
    }

    private Product findProduct(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}