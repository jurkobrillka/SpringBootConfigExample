package com.tms.springbootconfigexample.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * PHASE 6: demystifying auto-configuration "magic".
 *
 * {@code @EnableAutoConfiguration} (pulled in transitively by
 * {@code @SpringBootApplication} on the main class) works by scanning a list
 * of candidate configuration classes and, for each one, evaluating
 * {@code @Conditional...} annotations to decide whether to actually register
 * its beans. Spring Boot's own auto-configuration for a DataSource, for
 * example, is guarded by roughly "@ConditionalOnClass(DataSource.class) +
 * @ConditionalOnMissingBean" - i.e. "only wire this up if a JDBC driver is on
 * the classpath, AND the developer hasn't already defined their own
 * DataSource bean". This class shows the same building blocks in a small,
 * project-specific example instead of framework internals.
 */
@Configuration
public class CustomAutoConfiguration {

    /**
     * {@code @ConditionalOnProperty}: this bean is only created if
     * "app.mail.enabled=true" is resolved from the environment (any source -
     * application.yml, a profile file, or an env var). Toggle
     * app.mail.enabled in application-dev.yml vs application-prod.yml and
     * watch this bean appear/disappear from the context - no code change
     * required, which is the entire point of externalized config from
     * PHASE 3/4.
     *
     * matchIfMissing = false means: if the property is absent entirely,
     * default to NOT creating the bean (fail closed - safer default for
     * something that sends real email).
     */
    @Bean
    @ConditionalOnProperty(prefix = "app.mail", name = "enabled", havingValue = "true", matchIfMissing = false)
    public MailNotifier mailNotifier() {
        return new MailNotifier();
    }

    /**
     * {@code @ConditionalOnClass}: this bean is only created if the given
     * class is present on the classpath at all - useful for optional
     * integrations (e.g. only wire up an H2-console helper bean if H2 itself
     * is actually a dependency, so this same @Configuration class could be
     * shared by a project that sometimes does and sometimes doesn't include
     * H2). Here it will always evaluate to true in THIS project because
     * pom.xml always includes the H2 driver - the point is the mechanism,
     * not this specific check.
     */
    @Bean
    @ConditionalOnClass(name = "org.h2.Driver")
    public String h2AvailabilityMarker() {
        return "H2 driver detected on classpath - dev profile can use an in-memory DB";
    }

    /**
     * Trivial placeholder bean so mailNotifier() above has a concrete type to
     * return - stands in for "a real email-sending service" you'd wire up in
     * a production app (e.g. a JavaMailSender wrapper or an SES/SendGrid client).
     */
    public static class MailNotifier {
        public void send(String to, String subject, String body) {
            System.out.println("[MailNotifier] would send to=" + to + " subject=" + subject);
        }
    }
}
