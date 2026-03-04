package mn.mobicom.eventmgmt.config;

import io.quarkus.runtime.annotations.RegisterForReflection;
import mn.mobicom.eventmgmt.model.NotificationCreateRequest;
import mn.mobicom.eventmgmt.model.NotificationDto;
import mn.mobicom.eventmgmt.model.NotificationListResponse;

/**
 * GraalVM Native Image reflection registration for all DTO classes.
 *
 * <p>Quarkus registers most application classes automatically, but classes
 * that are only referenced via Jackson deserialization (e.g. inside a
 * {@code Map<String,Object>} payload, or instantiated reflectively by the
 * REST client) must be explicitly declared here to be available at runtime
 * when the JVM class-loading layer is absent.
 *
 * <p>Adding a new DTO?  Add its class to the {@code targets} array below.
 * No code change anywhere else is required.
 *
 * <p>The {@code fields = true} / {@code methods = true} defaults on
 * {@link RegisterForReflection} ensure that both field-based and
 * constructor/method-based Jackson strategies work correctly.
 */
@RegisterForReflection(
        targets = {
                // ── Core notification DTOs ──────────────────────────────
                NotificationDto.class,
                NotificationCreateRequest.class,
                NotificationListResponse.class,

                // ── JDK time types — serialised by JavaTimeModule ────────
                java.time.OffsetDateTime.class,
                java.time.Instant.class,
                java.time.LocalDateTime.class,

                // ── Jackson JSR-310 deserialiser classes ─────────────────
                com.fasterxml.jackson.datatype.jsr310.JavaTimeModule.class,
                com.fasterxml.jackson.datatype.jsr310.ser.OffsetDateTimeSerializer.class,
                com.fasterxml.jackson.datatype.jsr310.deser.OffsetDateTimeDeserializer.class,

                // ── Standard collection impls that Jackson may instantiate
                java.util.LinkedHashMap.class,
                java.util.ArrayList.class,
        }
)
public class NativeReflectionConfig {
    // Intentionally empty — this class exists solely for its annotations.
}
