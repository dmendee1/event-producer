package mn.mobicom.eventmgmt.pipeline;

import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.kafka.api.IncomingKafkaRecordMetadata;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.bind.Jsonb;
import mn.mobicom.eventmgmt.model.NotificationCreateRequest;
import mn.mobicom.eventmgmt.model.NotificationDto;
import mn.mobicom.eventmgmt.service.NotificationService;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.jboss.logging.Logger;

import java.nio.charset.StandardCharsets;

/**
 * Kafka-to-REST pipeline for TMForum TMFC019 Event Management.
 *
 * <p>Message flow:
 * <pre>
 *   Kafka topic "tmf-events"
 *       │
 *       ▼ deserialize JSON → NotificationDto
 *       │ validate required fields
 *       │
 *       ▼ NotificationService.create(request)
 *       │
 *       ├─ SUCCESS → message.ack()
 *       └─ FAILURE → log error → message.nack(err)
 *                                  │
 *                                  └─ SmallRye routes to DLQ / retry topic
 *                                     per connector config
 * </pre>
 *
 * <p>The method signature {@code Uni<Void> process(Message<byte[]>)} is the
 * recommended SmallRye pattern for manual ack/nack control.  The framework
 * does NOT auto-ack; the pipeline must call {@link Message#ack()} or
 * {@link Message#nack(Throwable)} explicitly.
 *
 * <p>JSON-B (Yasson) deserialisation happens synchronously inside the pipeline
 * before any async work begins.  If deserialisation fails (malformed JSON) the
 * message is immediately nacked and routed to the DLQ without retrying.
 */
@ApplicationScoped
public class NotificationPipeline {

    private static final Logger LOG = Logger.getLogger(NotificationPipeline.class);

    @Inject
    NotificationService notificationService;

    @Inject
    Jsonb jsonb;

    /**
     * Entry point — consumes raw bytes from the {@code tmf-events} Kafka channel.
     *
     * <p>The channel is configured in {@code application.properties}:
     * <pre>
     *   mp.messaging.incoming.tmf-events.connector=smallrye-kafka
     *   mp.messaging.incoming.tmf-events.topic=tmf-events
     *   mp.messaging.incoming.tmf-events.value.deserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer
     * </pre>
     *
     * @param message raw Kafka message with byte-array payload
     * @return {@link Uni}&lt;{@link Void}&gt; — completes after ack or nack
     */
    @Incoming("tmf-events")
    public Uni<Void> process(Message<byte[]> message) {
        String topic  = extractTopic(message);
        String offset = extractOffset(message);

        LOG.infof("NotificationPipeline.process — topic=%s offset=%s", topic, offset);

        // ── 1. Deserialise ────────────────────────────────────────────── //
        NotificationDto dto;
        try {
            dto = jsonb.fromJson(new String(message.getPayload(), StandardCharsets.UTF_8),
                    NotificationDto.class);
        } catch (Exception deserEx) {
            LOG.errorf(deserEx,
                    "NotificationPipeline.process — deserialization failed topic=%s offset=%s",
                    topic, offset);
            // Malformed JSON — nack immediately (no retry makes sense here).
            return Uni.createFrom().completionStage(message.nack(deserEx));
        }

        // ── 2. Validate ───────────────────────────────────────────────── //
        String validationError = validate(dto);
        if (validationError != null) {
            LOG.errorf(
                    "NotificationPipeline.process — validation failed topic=%s offset=%s reason=%s",
                    topic, offset, validationError);
            IllegalArgumentException validationEx =
                    new IllegalArgumentException("Validation failed: " + validationError);
            return Uni.createFrom().completionStage(message.nack(validationEx));
        }

        // ── 3. Build request ──────────────────────────────────────────── //
        NotificationCreateRequest request = NotificationCreateRequest.from(dto);

        // ── 4. Call service → ack on success, nack on failure ─────────── //
        return notificationService.create(request)
                .onItem().transformToUni(created -> {
                    LOG.infof(
                            "NotificationPipeline.process — ack topic=%s offset=%s createdId=%s",
                            topic, offset, created.getId());
                    return Uni.createFrom().completionStage(message.ack());
                })
                .onFailure().recoverWithUni(err -> {
                    LOG.errorf(err,
                            "NotificationPipeline.process — nack topic=%s offset=%s eventType=%s",
                            topic, offset, dto.getEventType());
                    return Uni.createFrom().completionStage(message.nack(err));
                });
    }

    // ------------------------------------------------------------------ //
    //  Helpers                                                             //
    // ------------------------------------------------------------------ //

    /**
     * Validate that the deserialized DTO carries the minimum required fields.
     *
     * @return human-readable error string, or {@code null} if valid
     */
    private String validate(NotificationDto dto) {
        if (dto.getEventType() == null || dto.getEventType().isBlank()) {
            return "eventType is required";
        }
        if (dto.getEventTime() == null) {
            return "eventTime is required";
        }
        if (dto.getEvent() == null || dto.getEvent().isEmpty()) {
            return "event payload is required";
        }
        return null;
    }

    /** Extract Kafka topic from message metadata, falling back to "unknown". */
    private String extractTopic(Message<byte[]> message) {
        return message.getMetadata(IncomingKafkaRecordMetadata.class)
                .map(meta -> meta.getTopic())
                .orElse("unknown");
    }

    /** Extract Kafka partition offset from message metadata, falling back to "-1". */
    private String extractOffset(Message<byte[]> message) {
        return message.getMetadata(IncomingKafkaRecordMetadata.class)
                .map(meta -> String.valueOf(meta.getOffset()))
                .orElse("-1");
    }
}
