package com.session07_bai2.service;

import org.springframework.stereotype.Service;

@Service
public class ProductService {

    public void addProduct(String productName) {
        System.out.println("San pham da duoc them thanh cong: " + productName);
    }
}
