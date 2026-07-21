package com.tms.springbootconfigexample.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * Plain JPA entity - the persistence-layer representation of a product.
 *
 * MAPSTRUCT TOPIC: this class is deliberately NOT exposed directly through
 * the REST API. It carries JPA-specific concerns (the {@code @Id}, the
 * generation strategy) that have nothing to do with what a client should see
 * or send. {@link com.tms.springbootconfigexample.dto.ProductDto} is the
 * public-facing shape, and {@link com.tms.springbootconfigexample.mapper.ProductMapper}
 * converts between the two at compile time - see that class for why that
 * beats exposing entities straight from a controller.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private BigDecimal price;
}
