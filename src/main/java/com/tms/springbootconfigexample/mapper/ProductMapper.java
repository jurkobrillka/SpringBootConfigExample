package com.tms.springbootconfigexample.mapper;

import com.tms.springbootconfigexample.domain.Product;
import com.tms.springbootconfigexample.dto.ProductDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * MAPSTRUCT TOPIC.
 *
 * MapStruct is an ANNOTATION PROCESSOR, not a runtime library: at compile
 * time it generates a plain Java class - literally
 * "ProductMapperImpl.java" implementing this interface field-by-field
 * ({@code target.setName(source.getName())}, etc) - into
 * target/generated-sources. Run `mvnw compile` and go look at that file.
 *
 * Compare that to writing the same mapping by hand:
 *   ProductDto dto = new ProductDto(product.getId(), product.getName(), product.getPrice());
 * ...for two fields that's trivial, but once an entity has 20 fields and
 * three related DTOs, hand-written mapping code becomes a huge, tedious,
 * error-prone (silently forgetting a field) surface. MapStruct removes both
 * the boilerplate AND the runtime cost - unlike ModelMapper/Dozer, which use
 * reflection at runtime, MapStruct's output is exactly the code you would
 * have written yourself, so it's effectively free at runtime.
 *
 * `componentModel = "spring"` is what makes MapStruct generate
 * ProductMapperImpl as a Spring {@code @Component}, so it can just be
 * constructor-injected like any other bean (see service/ProductService.java).
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR, // fail the BUILD if a target field is ever left unmapped
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProductMapper {

    ProductDto toDto(Product product);

    Product toEntity(ProductDto dto);

    /**
     * Partial update: copies only the non-null fields of {@code dto} onto the
     * existing {@code entity}, leaving the entity's id and any field the
     * caller didn't send untouched. This is what
     * NullValuePropertyMappingStrategy.IGNORE above enables - handy for a
     * PATCH-style endpoint.
     */
    void updateEntityFromDto(ProductDto dto, @MappingTarget Product entity);
}
