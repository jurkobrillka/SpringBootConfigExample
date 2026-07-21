package com.tms.springbootconfigexample.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * PHASE 2: type-safe configuration - the professional replacement for a pile
 * of {@code @Value} lookups.
 *
 * Binds the whole "app.*" tree from application.yml (and whichever profile
 * file is active) into ONE validated, immutable Java object:
 *
 *   app:
 *     payment: { api-url: ..., timeout-ms: ... }
 *     mail:    { from: ...,    enabled: ... }
 *
 * WHY A RECORD:
 * A Java record has exactly one canonical constructor, and Spring Boot 3+
 * automatically uses constructor binding for any @ConfigurationProperties
 * class that has a single parameterized constructor - no {@code @ConstructorBinding}
 * annotation needed anymore (that annotation is now only required if the class
 * has MULTIPLE constructors and you must disambiguate which one Spring should
 * bind to). A record also gives us immutability for free: once the app boots,
 * these values cannot be mutated by application code, which is exactly what
 * you want for config.
 *
 * WHY @Validated:
 * Jakarta Bean Validation annotations below (@NotBlank, @Positive, @Email...)
 * are only enforced because this class is annotated {@code @Validated}. If a
 * required key is missing or a value violates a constraint, the application
 * FAILS FAST at startup with a clear error instead of throwing a confusing
 * NullPointerException three requests into production traffic.
 *
 * IDE AUTOCOMPLETE:
 * The spring-boot-configuration-processor dependency (see pom.xml) scans this
 * class at compile time and generates META-INF/spring-configuration-metadata.json,
 * which is what makes your IDE offer "app.payment.api-url" as you type it in
 * application.yml, complete with the description from this Javadoc.
 */
@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        @NotNull @Valid Payment payment,
        @NotNull @Valid Mail mail) {

    /**
     * Nested configuration group - binds to "app.payment.*". Nested records
     * work the same way as the top-level one: one constructor, automatically
     * constructor-bound, no extra annotation required.
     */
    public record Payment(
            @NotBlank(message = "app.payment.api-url must be set") String apiUrl,
            @Positive(message = "app.payment.timeout-ms must be a positive number") int timeoutMs) {
    }

    /**
     * Binds to "app.mail.*". "from" is only required to be a valid email
     * address WHEN mail is enabled - Bean Validation alone can't express that
     * conditional rule, so a real project would add a class-level custom
     * validator here. Kept simple on purpose for study purposes.
     */
    public record Mail(
            @Email(message = "app.mail.from must be a valid email address") String from,
            boolean enabled) {
    }
}
