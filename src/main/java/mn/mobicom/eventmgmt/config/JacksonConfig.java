package mn.mobicom.eventmgmt.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.quarkus.jackson.ObjectMapperCustomizer;
import jakarta.inject.Singleton;

/**
 * Quarkus-idiomatic Jackson configuration for Quarkus Native.
 *
 * <p>Quarkus exposes a single shared {@link com.fasterxml.jackson.databind.ObjectMapper}
 * bean.  This customizer is called once at startup — safe for GraalVM AOT because
 * there are no reflective lookups at serialisation time.
 *
 * <p>Applied settings:
 * <ul>
 *   <li>Register {@link JavaTimeModule} so {@code OffsetDateTime} fields in
 *       {@link mn.mobicom.eventmgmt.model.NotificationDto} and
 *       {@link mn.mobicom.eventmgmt.model.NotificationCreateRequest} round-trip
 *       correctly as ISO-8601 strings.</li>
 *   <li>Disable {@code WRITE_DATES_AS_TIMESTAMPS} — we always want
 *       {@code "2024-03-04T09:00:00+08:00"}, never a numeric epoch array.</li>
 *   <li>Disable {@code FAIL_ON_UNKNOWN_PROPERTIES} — forward-compatible with
 *       new fields added by the downstream API without a code change here.</li>
 *   <li>Disable {@code FAIL_ON_EMPTY_BEANS} — avoids accidental failures if
 *       an empty DTO is serialised during error-path logging.</li>
 * </ul>
 *
 * <p>{@code @Singleton} (not {@code @ApplicationScoped}) is intentional:
 * CDI proxy wrapping an ObjectMapper customizer is unnecessary overhead.
 */
@Singleton
public class JacksonConfig implements ObjectMapperCustomizer {

    @Override
    public void customize(com.fasterxml.jackson.databind.ObjectMapper mapper) {
        // ── Time handling ──────────────────────────────────────────────── //
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(SerializationFeature.WRITE_DURATIONS_AS_TIMESTAMPS);

        // ── Deserialization leniency ───────────────────────────────────── //
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.disable(DeserializationFeature.ADJUST_DATES_TO_CONTEXT_TIME_ZONE);

        // ── Serialization safety ───────────────────────────────────────── //
        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }
}
