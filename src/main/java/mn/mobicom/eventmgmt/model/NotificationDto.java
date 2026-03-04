package mn.mobicom.eventmgmt.model;

import jakarta.json.bind.annotation.JsonbProperty;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * TMF688-aligned Notification DTO.
 *
 * <p>Serialised with Jakarta JSON-B (Yasson).  Unknown JSON fields are ignored
 * by default — no annotation required.  Null fields are omitted by default.
 */
public class NotificationDto {

    /** Unique notification identifier (server-assigned on create). */
    private String id;

    /** Human-readable reference href. */
    private String href;

    /**
     * TMForum event type discriminator.
     * Example: {@code "tmf-api:TMF688:v4:NotificationCreateEvent"}
     */
    @JsonbProperty("eventType")
    private String eventType;

    /** ISO-8601 timestamp — Yasson serialises OffsetDateTime natively. */
    @JsonbProperty("eventTime")
    private OffsetDateTime eventTime;

    /** Correlation id propagated from the originating Kafka message. */
    @JsonbProperty("correlationId")
    private String correlationId;

    /** Originating domain (e.g. "billing", "network", "crm"). */
    private String domain;

    /** Priority: LOW | MEDIUM | HIGH | CRITICAL */
    private String priority;

    /** Notification delivery status: PENDING | SENT | FAILED | ACKNOWLEDGED */
    private String status;

    /**
     * Arbitrary event payload.  Kept as {@link Map} to avoid tight coupling
     * to individual event schemas; downstream consumers deserialize as needed.
     */
    @JsonbProperty("event")
    private Map<String, Object> event;

    // ------------------------------------------------------------------ //
    //  Constructors                                                         //
    // ------------------------------------------------------------------ //

    public NotificationDto() {
    }

    // ------------------------------------------------------------------ //
    //  Accessors                                                            //
    // ------------------------------------------------------------------ //

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHref() {
        return href;
    }

    public void setHref(String href) {
        this.href = href;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public OffsetDateTime getEventTime() {
        return eventTime;
    }

    public void setEventTime(OffsetDateTime eventTime) {
        this.eventTime = eventTime;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Map<String, Object> getEvent() {
        return event;
    }

    public void setEvent(Map<String, Object> event) {
        this.event = event;
    }

    @Override
    public String toString() {
        return "NotificationDto{id='" + id + "', eventType='" + eventType
                + "', status='" + status + "', correlationId='" + correlationId + "'}";
    }
}
