package com.nikhil.shophub.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class AdminKeyInterceptorTest {

    @Test
    void refusesEveryRequestWhenNoKeyIsConfigured() {
        var interceptor = new AdminKeyInterceptor("");
        var request = new MockHttpServletRequest("GET", "/api/admin/orders");
        request.addHeader(AdminKeyInterceptor.HEADER, "");
        var response = new MockHttpServletResponse();

        assertThat(interceptor.preHandle(request, response, null)).isFalse();
        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void letsCorsPreflightThrough() {
        var interceptor = new AdminKeyInterceptor("secret");
        var request = new MockHttpServletRequest("OPTIONS", "/api/admin/orders");

        assertThat(interceptor.preHandle(request, new MockHttpServletResponse(), null)).isTrue();
    }
}
