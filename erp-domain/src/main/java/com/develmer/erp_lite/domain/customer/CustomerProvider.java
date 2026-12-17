package com.develmer.erp_lite.domain.customer;

import com.develmer.erp_lite.domain.order.Customer;

import java.util.Optional;

/**
 * Port for external service for JSONPlaceholder
 */
public interface CustomerProvider {

    Optional<CustomerInfo> findById(Long id);
    Boolean existsById(Long id);
}
