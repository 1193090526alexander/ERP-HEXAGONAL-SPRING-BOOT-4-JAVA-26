package com.develmer.erp_lite.domain.customer;
/**
 * Value object inmutable for JSONPlaceholder API

 */
public record CustomerInfo(
        Long id,
        String name,
        String email,
        String phone,
        String addres,
        String city,
        String zipcode,
        String companyName
) {
    public CustomerInfo{
        if (id == null) {
            throw new IllegalArgumentException("id is null");
        }
        if (name == null ||  name.isEmpty()) {
            throw new IllegalArgumentException("name is null or empty");
        }
        if (email == null || email.isEmpty()) {}
    }
}
