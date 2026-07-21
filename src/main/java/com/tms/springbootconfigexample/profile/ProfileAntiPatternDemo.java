package com.tms.springbootconfigexample.profile;

import com.tms.springbootconfigexample.config.AppProperties;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * PHASE 4: what belongs in a Spring Profile, and what must NEVER go there.
 *
 * <h2>Belongs in a profile (infrastructure wiring):</h2>
 * <ul>
 *   <li>Database connection - see application-dev.yml (H2) vs application-prod.yml (Postgres)</li>
 *   <li>External integration endpoints - sandbox vs real payment gateway URL,
 *       see {@link AppProperties.Payment#apiUrl()}</li>
 *   <li>Logging verbosity - DEBUG in dev, WARN in prod</li>
 * </ul>
 *
 * <h2>Does NOT belong in a profile (business logic / security):</h2>
 * <ul>
 *   <li>Branching business behaviour on the active profile</li>
 *   <li>Hardcoded secrets in any application-*.yml file, even "just for dev"</li>
 * </ul>
 */
@Component
public class ProfileAntiPatternDemo {

    private final Environment environment;
    private final AppProperties appProperties;

    public ProfileAntiPatternDemo(Environment environment, AppProperties appProperties) {
        this.environment = environment;
        this.appProperties = appProperties;
    }

    /**
     * THE RIGHT WAY: the code doesn't know or care which profile is active.
     * It always calls "the configured payment URL" - the PROFILE decides
     * whether that URL points at a sandbox or the real gateway, not an
     * if/else in this method. Same JAR, same code path, in every environment -
     * this is the 12-Factor "build once, configure per environment" rule
     * from PHASE 5.
     */
    public String correctUsage() {
        return "Calling payment gateway at: " + appProperties.payment().apiUrl();
    }

    /**
     * THE ANTI-PATTERN, kept here ONLY as a worked, commented-out example -
     * never write real code like this.
     *
     * <pre>{@code
     * public void processPayment(Payment payment) {
     *     if (environment.acceptsProfiles(Profiles.of("dev"))) {
     *         // "just skip validation in dev to move faster" - DO NOT DO THIS.
     *         // Now dev and prod run genuinely different logic, so a bug that
     *         // only exists in the validated path (prod) has never been
     *         // exercised by anyone until it's live. The whole point of
     *         // testing in dev is that dev runs the SAME code as prod.
     *         savePaymentWithoutValidation(payment);
     *         return;
     *     }
     *     validateAndSavePayment(payment);
     * }
     * }</pre>
     *
     * The fix: validation either always runs, or it's controlled by an
     * explicit, typed feature flag from {@link AppProperties} (a decision
     * made in configuration, logged and visible) - never an inline check
     * against which profile happens to be active.
     */
    public String antiPatternExplanation() {
        return "See the Javadoc on this method - active profile is currently: "
                + String.join(",", environment.getActiveProfiles());
    }
}
