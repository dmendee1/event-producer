package mn.mobicom.eventmgmt.model;

import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Request body for POST /notification.
 *
 * <p>Validated at the pipeline ingress before the REST call is made.
 */
public class NotificationCreateRequest {

    @NotBlank(message = "eventType must not be blank")
    @JsonbProperty("eventType")
    private String eventType;

    @NotNull(message = "eventTime must not be null")
    @JsonbProperty("eventTime")
    private OffsetDateTime eventTime;

    @JsonbProperty("correlationId")
    private String correlationId;

    private String domain;

    /** LOW | MEDIUM | HIGH | CRITICAL — defaults to MEDIUM when absent. */
    private String priority = "MEDIUM";

    @NotNull(message = "event payload must not be null")
    @JsonbProperty("event")
    private Map<String, Object> event;

    // ------------------------------------------------------------------ //
    //  Constructors                                                         //
    // ------------------------------------------------------------------ //

    public NotificationCreateRequest() {
    }

    /** Convenience factory used from the Kafka pipeline. */
    public static NotificationCreateRequest from(NotificationDto source) {
        NotificationCreateRequest req = new NotificationCreateRequest();
        req.setEventType(source.getEventType());
        req.setEventTime(source.getEventTime());
        req.setCorrelationId(source.getCorrelationId());
        req.setDomain(source.getDomain());
        req.setPriority(source.getPriority() != null ? source.getPriority() : "MEDIUM");
        req.setEvent(source.getEvent());
        return req;
    }

    // ------------------------------------------------------------------ //
    //  Accessors                                                            //
    // ------------------------------------------------------------------ //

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

    public Map<String, Object> getEvent() {
        return event;
    }

    public void setEvent(Map<String, Object> event) {
        this.event = event;
    }
}
