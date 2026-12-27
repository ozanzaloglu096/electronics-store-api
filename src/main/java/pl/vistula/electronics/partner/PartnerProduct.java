package pl.vistula.electronics.partner;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.Map;

/** Product received from the partner's REST API. Unknown fields are ignored, so the partner can add new ones. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PartnerProduct(
        Long id,
        String sku,
        String name,
        String description,
        String category,
        BigDecimal price,
        String currency,
        Integer stock,
        Map<String, Object> attributes,
        Source source) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Source(String studentId, String application) {
    }
}
