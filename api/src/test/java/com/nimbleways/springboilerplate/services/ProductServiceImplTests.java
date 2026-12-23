package com.nimbleways.springboilerplate.services;


import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.junit.jupiter.api.Test;


import static org.junit.Assert.assertEquals;

import static org.junit.Assert.assertNotNull;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductServiceImplTests {


    @Autowired
    private ProductRepository productRepository;

    @Test
    void CreateProduct() {

        Product product = new Product(
                null, 15, 30, "NORMAL", "RJ45 Cable",
                null, null, null
        );

        // WHEN
        Product savedProduct = productRepository.save(product);

        // THEN
        assertNotNull(savedProduct.getId());
        assertEquals("RJ45 Cable", savedProduct.getName());
        assertEquals("NORMAL", savedProduct.getType());
    }
}
