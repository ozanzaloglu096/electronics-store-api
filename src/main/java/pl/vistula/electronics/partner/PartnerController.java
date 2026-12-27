package pl.vistula.electronics.partner;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Gives the web interface the products that the backend retrieved from the partner's API. */
@RestController
public class PartnerController {

    private final PartnerClient client;

    public PartnerController(PartnerClient client) {
        this.client = client;
    }

    @GetMapping("/api/external/products")
    public PartnerCatalog externalProducts() {
        return client.fetchProducts();
    }
}
