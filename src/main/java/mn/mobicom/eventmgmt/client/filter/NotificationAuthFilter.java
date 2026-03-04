package mn.mobicom.eventmgmt.client.filter;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;
import jakarta.ws.rs.ext.Provider;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.util.UUID;

/**
 * Outbound request filter applied to every call made by {@link mn.mobicom.eventmgmt.client.NotificationClient}.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Inject {@code Authorization: Bearer <token>} header from config.</li>
 *   <li>Inject {@code X-Client-Id} header for service-to-service tracing.</li>
 *   <li>Generate a fresh {@code X-Correlation-Id} (UUID v4) per request so that
 *       each call is individually traceable in downstream logs.</li>
 * </ul>
 *
 * <p>Registered via {@code @RegisterProvider} on the client interface — no manual
 * registration required.
 *
 * <p>Config properties (set in application.properties or env vars):
 * <pre>
 *   notification.api.key        — Bearer token value
 *   notification.api.client-id  — client identifier string
 * </pre>
 */
@Provider
@ApplicationScoped
public class NotificationAuthFilter implements ClientRequestFilter {

    private static final Logger LOG = Logger.getLogger(NotificationAuthFilter.class);

    static final String HEADER_AUTHORIZATION   = "Authorization";
    static final String HEADER_X_CLIENT_ID     = "X-Client-Id";
    static final String HEADER_X_CORRELATION_ID = "X-Correlation-Id";

    /**
     * Bearer token injected from {@code notification.api.key}.
     * Provide via env var {@code NOTIFICATION_API_KEY} in Kubernetes.
     */
    @ConfigProperty(name = "notification.api.key")
    String apiKey;

    /**
     * Client identifier injected from {@code notification.api.client-id}.
     * Typically the service name, e.g. {@code "mobicom-event-producer"}.
     */
    @ConfigProperty(name = "notification.api.client-id")
    String clientId;

    @Override
    public void filter(ClientRequestContext requestContext) throws IOException {
        String correlationId = UUID.randomUUID().toString();

        requestContext.getHeaders().putSingle(HEADER_AUTHORIZATION,    "Bearer " + apiKey);
        requestContext.getHeaders().putSingle(HEADER_X_CLIENT_ID,      clientId);
        requestContext.getHeaders().putSingle(HEADER_X_CORRELATION_ID, correlationId);

        LOG.infof("NotificationAuthFilter — method=%s uri=%s correlationId=%s clientId=%s",
                requestContext.getMethod(),
                requestContext.getUri(),
                correlationId,
                clientId);
    }
}
