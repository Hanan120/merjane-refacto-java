package com.nimbleways.springboilerplate.services.implementations;

import java.time.LocalDate;

import com.nimbleways.springboilerplate.services.NotificationService;
import com.nimbleways.springboilerplate.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {


    private  final ProductRepository pr;
    private  final NotificationService ns;

    @Override
    public void notifyDelay(int leadTime, Product p) {
        p.setLeadTime(leadTime);
        pr.save(p);
        ns.sendDelayNotification(leadTime, p.getName());
    }

    private void handleNormalProduct(Product p) {
        if (p.getAvailable() != null && p.getAvailable() > 0 ) {
            p.setAvailable(p.getAvailable() - 1);
            pr.save(p);
        } else if (p.getLeadTime() != null && p.getLeadTime() > 0){
            notifyDelay(p.getLeadTime(), p);
        }
    }

    private void handleSeasonalProduct(Product p) {

        LocalDate today = LocalDate.now();

        boolean seasonActive = today.isAfter(p.getSeasonStartDate()) && today.isBefore(p.getSeasonEndDate());

        if (!seasonActive) {
            ns.sendOutOfStockNotification(p.getName());
            return;
        }

        if (p.getAvailable() != null && p.getAvailable() > 0) {
            p.setAvailable(p.getAvailable() - 1);
            pr.save(p);
            return;
        }

        if (today.plusDays(p.getLeadTime()).isAfter(p.getSeasonEndDate())) {
            ns.sendOutOfStockNotification(p.getName());
            p.setAvailable(0);
            pr.save(p);
        } else {
            notifyDelay(p.getLeadTime(), p);
        }
    }

    private void handleExpiredProduct(Product p) {
        LocalDate today = LocalDate.now();

        if (p.getExpiryDate().isBefore(today)) {
            ns.sendExpirationNotification(p.getName(), p.getExpiryDate());
            p.setAvailable(0);
            pr.save(p);
            return;
        }

        if (p.getAvailable() != null && p.getAvailable() > 0) {
            p.setAvailable(p.getAvailable() - 1);
            pr.save(p);
        }
    }



    @Override
    public void processProduct(Product p) {
        switch (p.getType()) {
            case "NORMAL":
                handleNormalProduct(p);
                break;

            case "SEASONAL":
                handleSeasonalProduct(p);
                break;

            case "EXPIRABLE":
                handleExpiredProduct(p);
                break;

            default:
                throw new IllegalArgumentException(
                        "Unknown product type: " + p.getType());
        }
    }
}