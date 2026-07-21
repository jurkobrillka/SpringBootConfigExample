package com.tms.springbootconfigexample.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * PHASE 1: property injection with {@code @Value}.
 *
 * This is the "basic" way to pull a value out of application.yml / .properties /
 * env vars into a Java field. It works, but it does NOT validate, does NOT
 * group related properties into an object, and scatters "${...}" string
 * literals across the codebase - typos in the key name fail silently at
 * runtime instead of at startup. That's exactly the pain PHASE 2's
 * {@code @ConfigurationProperties} (see {@link AppProperties}) fixes.
 *
 * Keep {@code @Value} for one-off, low-stakes values (feature flags, a single
 * banner message); reach for {@code @ConfigurationProperties} for anything
 * with more than one or two related keys.
 */
@Component
public class ValueInjectionDemo {

    // FIELD INJECTION with a default fallback.
    // Syntax: ${property.key:defaultIfMissing}. Because application.yml leaves
    // "greeting.message" commented out, this will resolve to the default text
    // below at startup - uncomment the key in application.yml to see it change
    // without touching this class.
    @Value("${greeting.message:Hello, default value!}")
    private String greetingMessage;

    // No default here on purpose: if "server.port" were ever missing, Spring
    // would fail to start with a clear error rather than silently guessing.
    // server.port always exists (Boot ships a built-in default of 8080), so
    // this is a safe example of injecting a value with NO fallback.
    @Value("${server.port}")
    private int serverPort;

    private final String constructorInjectedAppName;

    // CONSTRUCTOR INJECTION - the preferred style for required values, because
    // the object can never exist in a half-initialized state, and it's trivial
    // to unit-test (just call the constructor with a literal String, no
    // Spring context needed).
    public ValueInjectionDemo(@Value("${spring.application.name}") String applicationName) {
        this.constructorInjectedAppName = applicationName;
    }

    private boolean setterInjectedFlag;

    // SETTER INJECTION - rarely used today, shown here only because it still
    // shows up in older codebases and interviews sometimes ask about all three
    // styles. Field and constructor injection cover almost every real case.
    @Value("${app.mail.enabled:false}")
    public void setSetterInjectedFlag(boolean value) {
        this.setterInjectedFlag = value;
    }

    @PostConstruct
    void logInjectedValues() {
        System.out.println("[ValueInjectionDemo] greeting.message      = " + greetingMessage);
        System.out.println("[ValueInjectionDemo] server.port           = " + serverPort);
        System.out.println("[ValueInjectionDemo] spring.application.name = " + constructorInjectedAppName);
        System.out.println("[ValueInjectionDemo] app.mail.enabled      = " + setterInjectedFlag);
    }
}
