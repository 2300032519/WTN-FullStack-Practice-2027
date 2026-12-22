package com.wipro.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/** Global filter: runs for every request that passes through the gateway. */
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long start = System.currentTimeMillis();
        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getURI().getPath();
        exchange.getResponse().getHeaders().add("X-Served-Through", "api-gateway");

        return chain.filter(exchange).then(Mono.fromRunnable(() ->
                log.info("{} {} -> {} ({} ms)", method, path,
                        exchange.getResponse().getStatusCode(), System.currentTimeMillis() - start)));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
