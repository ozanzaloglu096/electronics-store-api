package pl.vistula.electronics.product;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Adds sample products the first time the application starts with an empty database. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository repository;

    public DataSeeder(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                product("EL-1001", "UltraBook 14", "14-inch laptop, 16 GB RAM, 512 GB SSD", "Laptops", "3899.00", 12, "Novatek", 24),
                product("EL-1002", "Phone X5", "6.1-inch OLED smartphone, 128 GB", "Smartphones", "2199.00", 30, "Orbit", 24),
                product("EL-1003", "Tab 11", "11-inch tablet for study and drawing", "Tablets", "1499.00", 18, "Orbit", 24),
                product("EL-1004", "QuietBeat 700", "Over-ear headphones with noise cancelling", "Audio", "849.00", 25, "Sonique", 12),
                product("EL-1005", "ViewPro 27", "27-inch QHD monitor, 144 Hz", "Monitors", "1199.00", 9, "Novatek", 36))
                .stream().map(Product::new).toList());
    }

    private static ProductRequest product(String sku, String name, String description, String category,
                                          String price, int stock, String brand, int warranty) {
        return new ProductRequest(sku, name, description, category, new BigDecimal(price), stock, brand, warranty);
    }
}
