package com.nikhil.shophub;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * A freshly started app whose very first request is the plain product list (what the home page
 * loads). Its own context, so no earlier search has warmed up the query.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.application.name=first-visit")
@Testcontainers
class FirstVisitIntegrationTest {

    @Container @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired TestRestTemplate rest;

    @Test
    void unfilteredProductListWorksAsTheFirstRequest() {
        assertThat(rest.getForEntity("/api/products", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
