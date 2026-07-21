package com.tms.springbootconfigexample.service;

import com.tms.springbootconfigexample.config.CacheConfig;
import com.tms.springbootconfigexample.domain.Product;
import com.tms.springbootconfigexample.dto.ProductDto;
import com.tms.springbootconfigexample.mapper.ProductMapper;
import com.tms.springbootconfigexample.repository.ProductRepository;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * CACHING TOPIC, worked end-to-end - this is the "caching in a RESTful
 * service" example. PHASE 5-stateless: this class holds no instance state at
 * all, only injected collaborators - all "state" (the products, and the
 * cache entries) lives outside this bean, in the DB and the CacheManager
 * respectively. See config/CacheConfig.java for what backs
 * {@code @Cacheable} here, and profile/StatelessVsStatefulDemo.java for why
 * that matters.
 */
@Service
public class ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * READ path: {@code @Cacheable} runs the method body ONLY on a cache
     * miss. On a hit, Spring returns the cached value directly and the
     * method body (the actual database round-trip) never executes at all -
     * that's the entire performance win. `key = "#id"` means each distinct
     * product id gets its own cache entry, keyed under the "products" cache
     * declared in CacheConfig.
     */
    @Cacheable(cacheNames = CacheConfig.PRODUCTS_CACHE, key = "#id")
    public ProductDto getProduct(Long id) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No product with id " + id));
        return mapper.toDto(product);
    }

    // Deliberately NOT cached: a "list everything" query has no single,
    // stable cache key that matches individual @Cacheable/@CacheEvict(key
    // = "#id") entries above, and it changes every time any single product
    // changes - caching it well needs a different strategy (e.g. a
    // short TTL, or evicting it with @CacheEvict(allEntries = true)
    // alongside every write, both intentionally out of scope for this demo).
    public List<ProductDto> listProducts() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    /**
     * WRITE path: {@code @CachePut} ALWAYS runs the method body (unlike
     * {@code @Cacheable}, it never skips execution), then stores whatever it
     * returns into the cache under the given key - keeping the cache
     * consistent with what was just written instead of leaving a stale
     * entry behind for the next {@code @Cacheable} read to serve.
     * `#result.id()` reads the id off the method's own return value, since
     * a brand-new product has no id until after {@code save()} assigns one.
     */
    @CachePut(cacheNames = CacheConfig.PRODUCTS_CACHE, key = "#result.id()")
    public ProductDto createProduct(ProductDto newProduct) {
        Product saved = repository.save(mapper.toEntity(newProduct));
        return mapper.toDto(saved);
    }

    @CachePut(cacheNames = CacheConfig.PRODUCTS_CACHE, key = "#id")
    public ProductDto updateProduct(Long id, ProductDto changes) {
        Product existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No product with id " + id));
        mapper.updateEntityFromDto(changes, existing);
        return mapper.toDto(repository.save(existing));
    }

    /**
     * DELETE path ("mazanie" = deletion): {@code @CacheEvict} removes the
     * single entry for this id so a subsequent {@code @Cacheable} read
     * can't return a stale reference to a row that no longer exists in the
     * database. Evicting BEFORE or AFTER the delete both work; evicting
     * after (the default, {@code beforeInvocation = false}) is safer -
     * if the DB delete throws, the cache entry is correctly left untouched.
     */
    @CacheEvict(cacheNames = CacheConfig.PRODUCTS_CACHE, key = "#id")
    public void deleteProduct(Long id) {
        repository.deleteById(id);
    }

    /**
     * BULK invalidation ("prehadzovanie" = wholesale rebuild): wipes every
     * entry in the "products" cache at once. Use this after a bulk
     * operation (an import job, a batch price update) where evicting
     * entries one at a time would be both slower and easy to get wrong -
     * simpler and safer to just start the cache from empty and let
     * {@code @Cacheable} repopulate it lazily as reads come back in.
     */
    @CacheEvict(cacheNames = CacheConfig.PRODUCTS_CACHE, allEntries = true)
    public void evictAllProducts() {
        // no body needed - the annotation does all the work. A common
        // pattern is to still call this after a batch write, e.g.:
        // repository.saveAll(bulkUpdatedProducts);
    }
}
