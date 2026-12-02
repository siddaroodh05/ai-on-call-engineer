package com.siddu.ecommerce.service;

import com.siddu.ecommerce.repository.Productrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final Productrepository productrepository;
    @Autowired
    public ProductService(Productrepository productrepository) {
        this.productrepository = productrepository;
    }

    public void simulateNullPointer() {
        String productName = null;

        // Deliberately trigger NullPointerException
        productName.length();
    }

    public void simulateDatabaseError() {
        productrepository.simulateDatabaseError();
    }
}
