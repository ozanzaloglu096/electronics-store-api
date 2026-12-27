package pl.vistula.electronics.product;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Product in the JSON format agreed with the partner application.
 * Fields that only this shop has (brand, warranty) go into "attributes",
 * so both applications can keep their own data model.
 */
public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        String category,
        BigDecimal price,
        String currency,
        int stock,
        Map<String, Object> attributes,
        Source source) {

    public record Source(String studentId, String application) {
    }

    static final Source SOURCE = new Source("79789", "Ozan Electronics");

    static ProductResponse from(Product p) {
        Map<String, Object> attributes = new LinkedHashMap<>();
        attributes.put("brand", p.getBrand());
        attributes.put("warrantyMonths", p.getWarrantyMonths());
        return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getDescription(), p.getCategory(),
                p.getPrice(), "PLN", p.getStock(), attributes, SOURCE);
    }
}
