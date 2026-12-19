package com.nikhil.shophub;

import static org.assertj.core.api.Assertions.assertThat;

import com.nikhil.shophub.dto.OrderResponse;
import com.nikhil.shophub.dto.ProductDto;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Runs the whole app against an empty, real PostgreSQL, the same way a fresh install starts. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.admin.api-key=" + ShopIntegrationTest.ADMIN_KEY)
@Testcontainers
class ShopIntegrationTest {

    static final String ADMIN_KEY = "test-admin-key";

    @Container @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired TestRestTemplate rest;

    @Test
    void catalogIsSeededOnFirstStart() {
        assertThat(products("")).hasSize(6);
    }

    @Test
    void searchAndCategoryFilterWork() {
        assertThat(products("?q=lamp")).extracting(ProductDto::name).containsExactly("Desk Lamp");
        assertThat(products("?category=electronics")).hasSize(2);
    }

    @Test
    void unknownProductIs404() {
        assertThat(rest.getForEntity("/api/products/9999", String.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void placingAnOrderTotalsItTakesStockAndShowsInRecentOrders() {
        ProductDto notebook = products("?q=notebook").get(0);

        var response = rest.postForEntity("/api/orders", order(notebook.id(), 3), OrderResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        OrderResponse placed = response.getBody();
        assertThat(placed.total()).isEqualByComparingTo(notebook.price().multiply(BigDecimal.valueOf(3)));
        assertThat(placed.createdAt()).isNotNull();
        assertThat(products("?q=notebook").get(0).stock()).isEqualTo(notebook.stock() - 3);
        assertThat(recentOrders()).extracting(OrderResponse::id).first().isEqualTo(placed.id());
    }

    @Test
    void orderingMoreThanInStockIsRejected() {
        ProductDto lamp = products("?q=lamp").get(0);
        var response = rest.postForEntity("/api/orders", order(lamp.id(), lamp.stock() + 1), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void invalidOrderIsRejected() {
        var bad = Map.of("customerName", "", "customerEmail", "not-an-email", "address", "x", "items", List.of());
        assertThat(rest.postForEntity("/api/orders", bad, String.class).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void adminOrdersNeedTheAdminKey() {
        assertThat(rest.getForEntity("/api/admin/orders", String.class).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(rest.exchange("/api/admin/orders", HttpMethod.GET, withAdminKey("wrong-key"), String.class)
                .getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(rest.exchange("/api/admin/orders", HttpMethod.GET, withAdminKey(ADMIN_KEY), String.class)
                .getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    private Map<String, Object> order(Long productId, int quantity) {
        return Map.of("customerName", "Test Buyer", "customerEmail", "buyer@example.com", "address", "1 Main St",
                "items", List.of(Map.of("productId", productId, "quantity", quantity)));
    }

    private List<ProductDto> products(String query) {
        return rest.exchange("/api/products" + query, HttpMethod.GET, null,
                new ParameterizedTypeReference<List<ProductDto>>() {}).getBody();
    }

    private List<OrderResponse> recentOrders() {
        return rest.exchange("/api/admin/orders", HttpMethod.GET, withAdminKey(ADMIN_KEY),
                new ParameterizedTypeReference<List<OrderResponse>>() {}).getBody();
    }

    private static HttpEntity<Void> withAdminKey(String key) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Admin-Key", key);
        return new HttpEntity<>(headers);
    }
}
