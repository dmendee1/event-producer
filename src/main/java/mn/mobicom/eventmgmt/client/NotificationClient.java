package mn.mobicom.eventmgmt.client;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import mn.mobicom.eventmgmt.client.filter.NotificationAuthFilter;
import mn.mobicom.eventmgmt.model.NotificationCreateRequest;
import mn.mobicom.eventmgmt.model.NotificationDto;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;

/**
 * Reactive REST client for the downstream Notification API (TMF688-aligned).
 *
 * <p>Configuration key: {@code notification-api}.
 * Set {@code quarkus.rest-client.notification-api.url} in application.properties.
 *
 * <p>All methods return {@link Uni} — no blocking calls, safe for Quarkus Native.
 * The auth filter ({@link NotificationAuthFilter}) injects Bearer token,
 * X-Client-Id, and X-Correlation-Id headers on every request.
 */
@RegisterRestClient(configKey = "notification-api")
@RegisterProvider(NotificationAuthFilter.class)
@Path("/notification")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface NotificationClient {

    /**
     * Retrieve a single notification by its server-assigned id.
     *
     * @param id server-assigned notification identifier
     * @return the matching {@link NotificationDto}
     */
    @GET
    @Path("/{id}")
    Uni<NotificationDto> getById(@PathParam("id") String id);

    /**
     * Create a new notification.
     *
     * @param request notification creation payload
     * @return the created {@link NotificationDto} (server fills in id, href, status)
     */
    @POST
    Uni<NotificationDto> create(NotificationCreateRequest request);

    /**
     * List notifications with optional filters.
     *
     * <p>All parameters are optional; omit to retrieve the first page unfiltered.
     *
     * @param domain     filter by originating domain (e.g. "billing")
     * @param status     filter by delivery status (PENDING | SENT | FAILED | ACKNOWLEDGED)
     * @param eventType  filter by TMForum event type discriminator
     * @param offset     zero-based pagination offset (default 0)
     * @param limit      maximum items to return (default 20, max 100)
     * @return list of matching {@link NotificationDto} items
     */
    @GET
    Uni<List<NotificationDto>> list(
            @QueryParam("domain")    String domain,
            @QueryParam("status")    String status,
            @QueryParam("eventType") String eventType,
            @QueryParam("offset")    Integer offset,
            @QueryParam("limit")     Integer limit);

    /**
     * Delete a notification by id.
     *
     * <p>The server returns 204 No Content on success; the {@link Void} uni
     * completes normally when the response is received.
     *
     * @param id server-assigned notification identifier
     * @return empty {@link Uni} completing on success
     */
    @DELETE
    @Path("/{id}")
    Uni<Void> deleteById(@PathParam("id") String id);
}
