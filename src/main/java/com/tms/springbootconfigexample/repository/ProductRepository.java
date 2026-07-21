package com.tms.springbootconfigexample.repository;

import com.tms.springbootconfigexample.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Standard Spring Data JPA repository - no implementation needed, Spring
 * generates one at runtime via a dynamic proxy. Included mainly so
 * service/ProductService.java has a real persistence layer to sit in front
 * of, which is what makes the {@code @Cacheable} example in that class
 * meaningful (caching only matters when the thing behind it - a DB call
 * here - is actually expensive to repeat).
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
