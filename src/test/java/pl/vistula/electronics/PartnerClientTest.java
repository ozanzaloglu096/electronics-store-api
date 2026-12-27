package pl.vistula.electronics;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import pl.vistula.electronics.partner.PartnerCatalog.Status;
import pl.vistula.electronics.partner.PartnerClient;

class PartnerClientTest {

    @Test
    void keepsLastDataWhenPartnerGoesDown() throws Exception {
        HttpServer partner = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        partner.createContext("/api/products", exchange -> {
            byte[] json = "[{\"id\":1,\"name\":\"Case\",\"price\":49.99,\"newField\":true}]".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, json.length);
            exchange.getResponseBody().write(json);
            exchange.close();
        });
        partner.start();
        var client = new PartnerClient("http://127.0.0.1:" + partner.getAddress().getPort() + "/", Duration.ofSeconds(2));

        assertThat(client.fetchProducts().status()).isEqualTo(Status.AVAILABLE);
        partner.stop(0);

        var result = client.fetchProducts();
        assertThat(result.status()).isEqualTo(Status.STALE);
        assertThat(result.products()).extracting("name").containsExactly("Case");
    }

    @Test
    void reportsUnavailableWhenThereIsNoEarlierData() {
        var client = new PartnerClient("http://127.0.0.1:1", Duration.ofSeconds(2));
        assertThat(client.fetchProducts().status()).isEqualTo(Status.UNAVAILABLE);
    }
}
