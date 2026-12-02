package com.siddu.ecommerce.Controllers;

import com.siddu.ecommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulate")
public class ProductController {
    private final ProductService productService;
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;

    }

    @GetMapping("/check")
    public String check(){
        return "check";
    }
    @GetMapping("/null-pointer")
    public String simulateNullPointer(){
        productService.simulateNullPointer();
        return "simulateNullPointer";
    }

    @GetMapping("/database-error")
    public void simulateDatabaseError() {
        productService.simulateDatabaseError();
    }
}
