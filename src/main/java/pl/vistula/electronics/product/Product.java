package pl.vistula.electronics.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "electronics_products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false, length = 60)
    private String brand;

    @Column(nullable = false)
    private int warrantyMonths;

    protected Product() {
        // required by JPA
    }

    public Product(ProductRequest request) {
        update(request);
    }

    public final void update(ProductRequest request) {
        this.sku = request.sku().trim();
        this.name = request.name().trim();
        this.description = request.description() == null ? "" : request.description().trim();
        this.category = request.category().trim();
        this.price = request.price();
        this.stock = request.stock();
        this.brand = request.brand().trim();
        this.warrantyMonths = request.warrantyMonths();
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }
    public String getBrand() { return brand; }
    public int getWarrantyMonths() { return warrantyMonths; }
}
