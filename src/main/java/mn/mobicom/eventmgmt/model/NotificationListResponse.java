package mn.mobicom.eventmgmt.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Collections;
import java.util.List;

/**
 * Paginated list wrapper returned by GET /notification.
 *
 * <p>TMForum APIs embed pagination metadata in HTTP response headers
 * ({@code X-Total-Count}, {@code X-Result-Count}) rather than the body,
 * so the body is simply a JSON array.  This wrapper is provided so that
 * Jackson can deserialize the array into a typed list via the REST client.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationListResponse {

    private List<NotificationDto> notifications;

    public NotificationListResponse() {
        this.notifications = Collections.emptyList();
    }

    public NotificationListResponse(List<NotificationDto> notifications) {
        this.notifications = notifications != null ? notifications : Collections.emptyList();
    }

    public List<NotificationDto> getNotifications() {
        return notifications;
    }

    public void setNotifications(List<NotificationDto> notifications) {
        this.notifications = notifications != null ? notifications : Collections.emptyList();
    }
}
