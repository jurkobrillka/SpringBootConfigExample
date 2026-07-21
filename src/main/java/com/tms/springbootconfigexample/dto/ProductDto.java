package com.tms.springbootconfigexample.dto;

import java.math.BigDecimal;

/**
 * MAPSTRUCT / API DESIGN TOPIC: the shape a client of the REST API actually
 * sees - a record, because a DTO is a plain, immutable data carrier with no
 * business behaviour. It intentionally mirrors {@link com.tms.springbootconfigexample.domain.Product}
 * closely in this simple example, but in a real project this is where you'd
 * DIVERGE from the entity: hide internal fields, rename things for the
 * public API, flatten/reshape nested entities, add computed fields - all
 * without touching the persistence model. That decoupling is the entire
 * reason DTOs + a mapper exist instead of returning entities directly from
 * a {@code @RestController}.
 */
public record ProductDto(Long id, String name, BigDecimal price) {
}
