package pl.vistula.electronics.partner;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import pl.vistula.electronics.partner.PartnerCatalog.Status;

/** The only class that talks to the partner application. It uses the partner's REST API, never its database. */
@Service
public class PartnerClient {

    private static final Logger log = LoggerFactory.getLogger(PartnerClient.class);

    private final String baseUrl;
    private final RestClient http;

    /** Last successful answer. It is shown when the partner is temporarily down. */
    private volatile PartnerCatalog lastGood;

    public PartnerClient(@Value("${partner.api-url:}") String apiUrl,
                         @Value("${partner.timeout:8s}") Duration timeout) {
        this.baseUrl = apiUrl.trim().replaceAll("/+$", "");
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(timeout)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build());
        factory.setReadTimeout(timeout);
        this.http = RestClient.builder().requestFactory(factory).build();
    }

    public PartnerCatalog fetchProducts() {
        if (baseUrl.isEmpty()) {
            return new PartnerCatalog(Status.NOT_CONFIGURED, "PARTNER_API_URL is not set", null, List.of());
        }
        try {
            PartnerProduct[] products = http.get().uri(baseUrl + "/api/products")
                    .retrieve().body(PartnerProduct[].class);
            if (products == null) {
                throw new RestClientException("empty response");
            }
            lastGood = new PartnerCatalog(Status.AVAILABLE, "Live data from the partner API",
                    Instant.now(), List.of(products));
            return lastGood;
        } catch (RestClientException e) {
            log.warn("Partner API is unavailable: {}", e.getMessage());
            PartnerCatalog cached = lastGood;
            if (cached != null) {
                return new PartnerCatalog(Status.STALE, "Partner API is unavailable, showing the last known data",
                        cached.fetchedAt(), cached.products());
            }
            return new PartnerCatalog(Status.UNAVAILABLE, "Partner API is temporarily unavailable", null, List.of());
        }
    }

    /**
     * Free hosting puts an idle application to sleep after 15 minutes. Both applications call each other's
     * /api/info, which keeps both awake. This endpoint does not use the partner's database.
     */
    @Scheduled(initialDelayString = "PT1M", fixedDelayString = "PT10M")
    void keepPartnerAwake() {
        if (baseUrl.isEmpty()) {
            return;
        }
        try {
            http.get().uri(baseUrl + "/api/info").retrieve().toBodilessEntity();
        } catch (RestClientException e) {
            log.info("Partner did not answer the keep-awake call: {}", e.getMessage());
        }
    }
}
