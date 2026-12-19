package net.busmate.booking.client;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * RestClient used by CatalogClient. It forwards the incoming request's
 * Cookie header, so the caller's accessToken cookie reaches Catalog
 * Service and its JWT filter can authenticate the call.
 * Without this, every service-to-service call would be 401.
 */
@Configuration
public class ClientConfig {

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        return builder
                .requestInterceptor((request, body, execution) -> {
                    ServletRequestAttributes attrs =
                            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                    if (attrs != null) {
                        HttpServletRequest httpRequest = attrs.getRequest();
                        String cookie = httpRequest.getHeader("Cookie");
                        if (cookie != null && !cookie.isBlank()) {
                            request.getHeaders().set("Cookie", cookie);
                        }
                    }
                    return execution.execute(request, body);
                })
                .build();
    }
}
