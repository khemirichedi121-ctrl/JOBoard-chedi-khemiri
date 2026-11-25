package com.awd.gateway.filter;

import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.ReactiveLoadBalancerClientFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Filtre utilitaire (non demande par l'atelier) : ecrit UNE ligne claire par requete
 * avec la route utilisee et l'instance finalement choisie.
 *
 *   >>> GATEWAY route=CANDIDAT  GET /candidat/candidates  ->  http://172.16.128.17:8091/mic1/candidates
 *
 * Il s'execute juste apres le LoadBalancer : on voit donc l'instance choisie
 * et on peut reconnaitre l'algorithme (alternance reguliere = Round Robin, ordre irregulier = Random).
 */
@Component
public class RoutingLogFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(RoutingLogFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        URI target = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR);
        log.info(">>> GATEWAY route={}  {} {}  ->  {}",
                route != null ? route.getId() : "?",
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI().getRawPath(),
                target);
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // juste apres le filtre du LoadBalancer (qui remplace lb://candidat par http://ip:port)
        return ReactiveLoadBalancerClientFilter.LOAD_BALANCER_CLIENT_FILTER_ORDER + 1;
    }
}
