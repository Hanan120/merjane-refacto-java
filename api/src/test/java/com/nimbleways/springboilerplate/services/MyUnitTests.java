package com.nimbleways.springboilerplate.services;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(SpringExtension.class)
@UnitTest
public class MyUnitTests {

    @Mock
    private NotificationService notificationService;
    @Mock
    private ProductRepository productRepository;
    @InjectMocks 
    private ProductService productService;

    @Test
    public void processNormalProductShouldNotifyDelayWhenStockIsEmpty(){
        // GIVEN
        Product product =new Product(null, 15, 0, "NORMAL", "RJ45 Cable", null, null, null);

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        assertEquals(15, product.getLeadTime());

        // THEN
        verify(productRepository, Mockito.times(1)).save(product);
        verify(notificationService, Mockito.times(1)).
                sendDelayNotification(product.getLeadTime(), product.getName());
    }

    @Test
    public void  processNormalProductShouldDecreaseAvailableStock(){
        // GIVEN
        Product product =new Product(null, 15, 0, "NORMAL", "RJ45 Cable", null, null, null);

        productService.processProduct(product);

        // THEN
        assertEquals(9, product.getAvailable());

        // THEN
        verify(productRepository, Mockito.times(1)).save(product);
        verify(notificationService, Mockito.times(1)).
                sendDelayNotification(product.getLeadTime(), product.getName());
    }
}