package com.hcl.spring_demo.repository;

import com.hcl.spring_demo.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    List<Product> findByTitle(String title);

    List<Product> findByTitleContainingIgnoreCase(String title);

    List<Product> findByCategoryIgnoreCase(String category);
}