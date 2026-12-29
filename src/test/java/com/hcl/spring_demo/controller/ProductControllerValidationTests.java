package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.model.ProductRating;
import com.hcl.spring_demo.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerValidationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductRepository productRepository;

    @Test
    void postRejectsInvalidFakeStoreProduct() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \",\"price\":-1,\"description\":\"\",\"category\":\"jewelery\",\"image\":\"x\",\"rating\":{\"rate\":6,\"count\":-1}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.price").exists())
                .andExpect(jsonPath("$.validationErrors['rating.rate']").exists());
        verifyNoInteractions(productRepository);
    }

    @Test
    void putRejectsInvalidProductFields() throws Exception {
        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"price\":-1,\"description\":\"d\",\"category\":\"c\",\"image\":\"i\",\"rating\":{\"rate\":2,\"count\":1}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.price").exists());
        verifyNoInteractions(productRepository);
    }

    @Test
    void patchRejectsInvalidPrice() throws Exception {
        mockMvc.perform(patch("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\":-2.0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.price").exists());
        verifyNoInteractions(productRepository);
    }

    @Test
    void patchUpdatesOnlyTheFieldsProvided() throws Exception {
        Product existing = product(1, "Old title");
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(patch("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated title\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.rating.rate").value(4.5));
        verify(productRepository).save(existing);
    }

    @Test
    void deleteRejectsNonPositiveId() throws Exception {
        mockMvc.perform(delete("/products/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.id").exists());
        verifyNoInteractions(productRepository);
    }

    @Test
    void deleteReturnsDeletedProduct() throws Exception {
        Product existing = product(1, "Example product");
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Example product"))
                .andExpect(jsonPath("$.rating.count").value(20));
        verify(productRepository).delete(existing);
    }

    @Test
    void paginationRejectsZeroPageSize() throws Exception {
        mockMvc.perform(get("/products/pagination").param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.size").exists());
        verifyNoInteractions(productRepository);
    }

    private Product product(Integer id, String title) {
        return new Product(id, title, new BigDecimal("9.99"), "Description", "electronics",
                "https://example.com/product.png", new ProductRating(4.5, 20));
    }
}