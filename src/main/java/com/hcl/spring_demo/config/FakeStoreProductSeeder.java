package com.hcl.spring_demo.config;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.repository.ProductRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
public class FakeStoreProductSeeder implements ApplicationRunner {

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    public FakeStoreProductSeeder(ProductRepository productRepository, ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (productRepository.count() != 0) {
            return;
        }

        try (InputStream input = new ClassPathResource("fakestore-products.json").getInputStream()) {
            List<Product> products = objectMapper.readValue(input, new TypeReference<>() { });
            products.forEach(product -> product.setId(null));
            productRepository.saveAll(products);
        }
    }
}