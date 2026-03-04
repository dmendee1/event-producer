package mn.mobicom.eventmgmt.config;

import io.quarkus.runtime.annotations.RegisterForReflection;
import mn.mobicom.eventmgmt.model.NotificationCreateRequest;
import mn.mobicom.eventmgmt.model.NotificationDto;
import mn.mobicom.eventmgmt.model.NotificationListResponse;

/**
 * GraalVM Native Image reflection registration for all DTO classes.
 *
 * <p>Quarkus registers most application classes automatically, but classes
 * that are only referenced via JSON-B deserialization (e.g. inside a
 * {@code Map<String,Object>} payload, or instantiated reflectively by the
 * REST client) must be explicitly declared here to be available at runtime
 * when the JVM class-loading layer is absent.
 *
 * <p>Adding a new DTO?  Add its class to the {@code targets} array below.
 * No code change anywhere else is required.
 */
@RegisterForReflection(
        targets = {
                // ── Core notification DTOs ──────────────────────────────
                NotificationDto.class,
                NotificationCreateRequest.class,
                NotificationListResponse.class,

                // ── JDK time types — serialised natively by Yasson ───────
                java.time.OffsetDateTime.class,
                java.time.Instant.class,
                java.time.LocalDateTime.class,

                // ── Standard collection impls that Yasson may instantiate
                java.util.LinkedHashMap.class,
                java.util.ArrayList.class,
        }
)
public class NativeReflectionConfig {
    // Intentionally empty — this class exists solely for its annotations.
}
