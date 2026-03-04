package mn.mobicom.eventmgmt.model;

import java.util.Collections;
import java.util.List;

/**
 * Paginated list wrapper returned by GET /notification.
 *
 * <p>TMForum APIs embed pagination metadata in HTTP response headers
 * ({@code X-Total-Count}, {@code X-Result-Count}) rather than the body,
 * so the body is simply a JSON array.  This wrapper holds the typed list
 * for the REST client response.
 */
public class NotificationListResponse {

    private List<NotificationDto> notifications;

    public NotificationListResponse() {
        this.notifications = Collections.emptyList();
    }

    public NotificationListResponse(List<NotificationDto> notifications) {
        this.notifications = notifications != null ? notifications : Collections.emptyList();
    }

    public List<NotificationDto> getNotifications() { return notifications; }
    public void setNotifications(List<NotificationDto> notifications) {
        this.notifications = notifications != null ? notifications : Collections.emptyList();
    }
}
