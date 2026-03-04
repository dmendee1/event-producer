package mn.mobicom.eventmgmt.service;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import mn.mobicom.eventmgmt.client.NotificationClient;
import mn.mobicom.eventmgmt.model.NotificationCreateRequest;
import mn.mobicom.eventmgmt.model.NotificationDto;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Application service for Notification operations.
 *
 * <p>Wraps {@link NotificationClient} with:
 * <ul>
 *   <li>{@code getById} — retry×3 with 500ms delay, 3s timeout, null fallback</li>
 *   <li>{@code create}  — log-and-rethrow on failure (caller decides retry)</li>
 *   <li>{@code getBatch} — parallel Multi fetch, individual failures recover to null</li>
 * </ul>
 *
 * <p>All methods are non-blocking.  {@code @Retry}, {@code @Timeout}, and
 * {@code @Fallback} are provided by SmallRye Fault Tolerance and are
 * compatible with Mutiny {@link Uni} return types in Quarkus 3.x.
 */
@ApplicationScoped
public class NotificationService {

    private static final Logger LOG = Logger.getLogger(NotificationService.class);

    @Inject
    @RestClient
    NotificationClient notificationClient;

    // ------------------------------------------------------------------ //
    //  getById — retry + timeout + fallback                                //
    // ------------------------------------------------------------------ //

    /**
     * Fetch a single notification, retrying up to 3 times on transient errors.
     *
     * <p>If all retries are exhausted or the 3-second wall-clock timeout fires,
     * {@link #getByIdFallback} returns {@code null} so the caller can decide
     * whether to skip or dead-letter.
     *
     * @param id notification identifier
     * @return {@link Uni} of {@link NotificationDto}, or {@code null} on total failure
     */
    @Retry(maxRetries = 3, delay = 500, delayUnit = ChronoUnit.MILLIS,
           retryOn = Exception.class)
    @Timeout(value = 3, unit = ChronoUnit.SECONDS)
    @Fallback(fallbackMethod = "getByIdFallback")
    public Uni<NotificationDto> getById(String id) {
        LOG.infof("NotificationService.getById — id=%s", id);
        return notificationClient.getById(id);
    }

    /**
     * Fallback invoked when {@link #getById} exhausts retries or times out.
     *
     * @param id notification identifier (same signature as primary method)
     * @return {@link Uni} of {@code null}
     */
    @SuppressWarnings("unused") // referenced by name in @Fallback
    public Uni<NotificationDto> getByIdFallback(String id) {
        LOG.warnf("NotificationService.getByIdFallback — id=%s — returning null", id);
        return Uni.createFrom().nullItem();
    }

    // ------------------------------------------------------------------ //
    //  create — log + rethrow                                              //
    // ------------------------------------------------------------------ //

    /**
     * Submit a new notification to the downstream API.
     *
     * <p>Errors are logged before being re-propagated so the Kafka pipeline
     * can nack the message and trigger its own retry/DLQ logic.
     *
     * @param request validated creation request
     * @return {@link Uni} of the created {@link NotificationDto}
     */
    public Uni<NotificationDto> create(NotificationCreateRequest request) {
        LOG.infof("NotificationService.create — eventType=%s correlationId=%s",
                request.getEventType(), request.getCorrelationId());

        return notificationClient.create(request)
                .onItem().invoke(created ->
                        LOG.infof("NotificationService.create — success id=%s href=%s",
                                created.getId(), created.getHref()))
                .onFailure().invoke(err ->
                        LOG.errorf(err,
                                "NotificationService.create — failed eventType=%s correlationId=%s",
                                request.getEventType(), request.getCorrelationId()))
                .onFailure().propagate();
    }

    // ------------------------------------------------------------------ //
    //  getBatch — parallel fetch, individual failures recover to null      //
    // ------------------------------------------------------------------ //

    /**
     * Fetch multiple notifications in parallel.
     *
     * <p>Each id is fetched concurrently via a {@link Multi} pipeline.
     * Individual failures are recovered to {@code null} so a single bad id
     * does not abort the whole batch; callers should filter out nulls.
     *
     * @param ids list of notification identifiers to fetch
     * @return {@link Uni} of a {@link List} of {@link NotificationDto}
     *         (may contain {@code null} entries for ids that failed)
     */
    public Uni<List<NotificationDto>> getBatch(List<String> ids) {
        LOG.infof("NotificationService.getBatch — count=%d", ids.size());

        return Multi.createFrom().iterable(ids)
                .onItem().transformToUniAndMerge(id ->
                        getById(id)
                                .onFailure().recoverWithNull()
                                .onItem().invoke(dto -> {
                                    if (dto == null) {
                                        LOG.warnf(
                                                "NotificationService.getBatch — id=%s recovered to null",
                                                id);
                                    }
                                }))
                .collect().asList()
                .onItem().invoke(results ->
                        LOG.infof("NotificationService.getBatch — fetched=%d requested=%d",
                                results.stream().filter(r -> r != null).count(),
                                ids.size()));
    }
}
