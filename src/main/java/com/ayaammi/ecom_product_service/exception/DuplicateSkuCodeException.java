package com.ayaammi.ecom_product_service.exception;

public class DuplicateSkuCodeException extends RuntimeException {
    public DuplicateSkuCodeException(String skuCode) {
        super("Product already exists with skuCode: " + skuCode);
    }
}
