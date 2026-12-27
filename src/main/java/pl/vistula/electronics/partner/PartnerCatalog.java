package pl.vistula.electronics.partner;

import java.time.Instant;
import java.util.List;

/**
 * Result of asking the partner for products.
 * AVAILABLE      - fresh data
 * STALE          - the partner did not answer, the last known data is returned
 * UNAVAILABLE    - the partner did not answer and there is no earlier data
 * NOT_CONFIGURED - PARTNER_API_URL is not set
 */
public record PartnerCatalog(Status status, String message, Instant fetchedAt, List<PartnerProduct> products) {

    public enum Status { AVAILABLE, STALE, UNAVAILABLE, NOT_CONFIGURED }
}
