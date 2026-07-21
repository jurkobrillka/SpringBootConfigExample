package com.tms.springbootconfigexample.profile;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * PHASE 5: stateless architecture.
 *
 * Spring beans like {@code @Service}, {@code @Component}, and
 * {@code @RestController} are SINGLETONS by default - one shared instance
 * serves every single HTTP request, from every user, concurrently. That
 * means any mutable instance field is effectively GLOBAL, shared, mutable
 * state - a recipe for race conditions and, worse, one user seeing another
 * user's data.
 *
 * <h2>Why it matters (12-Factor App, Factor III/VI):</h2>
 * If a bean is truly stateless, you can run 10 identical copies of this JAR
 * behind a load balancer and ANY instance can handle ANY request - that's
 * what makes horizontal scaling possible. The instant you cache per-user data
 * in an instance field, request #2 from that user might land on a different
 * instance that has never seen them, and the "cache" silently does nothing
 * (best case) or serves the WRONG user's data (worst case, if you keyed it
 * wrong). All real state has to live somewhere every instance can reach:
 * a database, or a shared/distributed cache like Redis - see
 * config/CacheConfig.java for exactly that swap (in-memory ConcurrentMapCache
 * locally vs RedisCacheManager in a real multi-instance deployment).
 */
@Component
public class StatelessVsStatefulDemo {

    /*
     * THE ANTI-PATTERN (do not copy this) - kept here only as a labelled
     * counter-example:
     *
     *   private String lastRequestedUserName; // <-- BUG: shared across ALL callers
     *
     *   public void rememberUser(String userName) {
     *       this.lastRequestedUserName = userName; // request A writes this...
     *   }
     *
     *   public String whoWasLast() {
     *       return this.lastRequestedUserName; // ...request B (a different user!)
     *                                           // might read it a millisecond later
     *   }
     *
     * There is exactly one instance of StatelessVsStatefulDemo in the whole
     * application. Every concurrent HTTP request calling these two methods
     * shares that one `lastRequestedUserName` field - it is not per-request,
     * not per-session, not per-user. This is the single most common cause of
     * "it worked on my machine with one user, broke in prod with real traffic."
     */

    // THE CORRECT PATTERN: no per-user data lives in this class at all.
    // Anything that needs to persist between requests goes into an external,
    // shared store that every instance of this bean (running on every server)
    // can see identically. A real Map<String,String> field like this is only
    // acceptable because it represents infrastructure-level, NOT user-specific,
    // read-only-after-startup data (a static lookup table) - never a place to
    // stash request-scoped state.
    private static final Map<String, String> STATUS_DESCRIPTIONS = Map.of(
            "PENDING", "Awaiting confirmation",
            "PAID", "Payment received",
            "FAILED", "Payment declined");

    public String describeStatus(String statusCode) {
        return STATUS_DESCRIPTIONS.getOrDefault(statusCode, "Unknown status");
    }

    // If you genuinely need fast, request-scoped, in-memory bookkeeping,
    // ConcurrentHashMap fixes the THREAD SAFETY problem but not the
    // STATELESSNESS problem - it still only exists on this one instance's
    // heap. It is shown here only to be explicit: "concurrent" and
    // "stateless" are two different concerns, don't confuse solving one for
    // solving the other.
    private final Map<String, Integer> requestCounterPerInstance = new ConcurrentHashMap<>();

    public int incrementAndGetLocalOnlyCounter(String key) {
        // Fine for a metric that's allowed to differ per-instance (e.g. "requests
        // handled by THIS pod since it booted", scraped by Prometheus per-instance).
        // NOT fine for anything that must be consistent across the whole cluster,
        // like "total times this user has done X" - that belongs in the database.
        return requestCounterPerInstance.merge(key, 1, Integer::sum);
    }
}
