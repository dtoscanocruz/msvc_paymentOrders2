package com.demo.payments.infrastructure.web.filter;

import com.demo.payments.application.port.out.AuditLogPort;
import com.demo.payments.domain.model.AuditLog;
import com.demo.payments.infrastructure.logging.MaskingUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Signal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.slf4j.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuditWebFilter implements WebFilter {

    private static final Logger log = LoggerFactory.getLogger(AuditWebFilter.class);
    private final AuditLogPort auditLogPort;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String requestId = exchange.getRequest().getHeaders().getFirst("X-Request-ID");
        if (requestId == null || requestId.isEmpty()) {
            requestId = UUID.randomUUID().toString();
        }

        String path = exchange.getRequest().getPath().pathWithinApplication().value();
        String method = exchange.getRequest().getMethod() != null ? exchange.getRequest().getMethod().name() : null;

        OffsetDateTime start = OffsetDateTime.now();
        LocalDateTime startedAt = LocalDateTime.ofInstant(start.toInstant(), ZoneId.systemDefault());
        MDC.put("requestId", requestId);

        final String reqId = requestId;
        final String pathFinal = path;
        final String methodFinal = method;
        final OffsetDateTime startFinal = start;
        final LocalDateTime startedAtFinal = startedAt;

        log.debug("[AuditWebFilter] enter requestId={} path={} method={}", reqId, pathFinal, methodFinal);

        // capture the request payload (simple approach: toString of query params; for body you'd need to cache body)
        String payload = exchange.getRequest().getURI().getQuery();

        Mono<String> usernameMono = exchange.getPrincipal().map(p -> p.getName()).defaultIfEmpty("");

        return usernameMono.flatMap(username ->
                chain.filter(exchange)
                        .materialize()
                        .flatMap((Signal<Void> signal) -> {
                            try {
                                OffsetDateTime end = OffsetDateTime.now();
                                LocalDateTime endedAt = LocalDateTime.ofInstant(end.toInstant(), ZoneId.systemDefault());
                                long elapsed = java.time.Duration.between(startFinal, end).toMillis();

                                Integer status = null;
                                if (exchange.getResponse() != null && exchange.getResponse().getStatusCode() != null) {
                                    status = exchange.getResponse().getStatusCode().value();
                                }

                                String traceId = extractTraceIdFromHeaders(exchange);
                                String maskedError = null;
                                if (signal.isOnError()) {
                                    maskedError = MaskingUtils.mask(signal.getThrowable() != null ? signal.getThrowable().getMessage() : null);
                                }

                                AuditLog audit = AuditLog.builder()
                                        .requestId(reqId)
                                        .path(pathFinal)
                                        .method(methodFinal)
                                        .username((username == null || username.isEmpty()) ? null : username)
                                        .status(status)
                                        .errorMessage(maskedError)
                                        .payload(payload)
                                        .startedAt(startedAtFinal)
                                        .endedAt(endedAt)
                                        .elapsedMs(elapsed)
                                        .traceId(traceId)
                                        .build();

                                return auditLogPort.save(audit)
                                        .doOnSuccess(a -> log.debug("[AuditWebFilter] saved audit id={} requestId={}", a.getId(), reqId))
                                        .doOnError(e -> log.error("[AuditWebFilter] failed to save audit for requestId=" + reqId, e))
                                        .flatMap(saved -> {
                                            // propagate original signal
                                            if (signal.isOnComplete()) return Mono.empty();
                                            if (signal.isOnError()) return Mono.error(signal.getThrowable());
                                            return Mono.empty();
                                        });

                            } finally {
                                MDC.remove("requestId");
                            }
                        })
                        .then()
        );
    }

    private String extractTraceIdFromHeaders(ServerWebExchange exchange) {
        // Check common trace headers
        String traceparent = exchange.getRequest().getHeaders().getFirst("traceparent");
        if (traceparent != null) {
            String[] parts = traceparent.split("-");
            if (parts.length >= 2) return parts[1];
        }
        String b3 = exchange.getRequest().getHeaders().getFirst("X-B3-TraceId");
        if (b3 != null) return b3;
        String traceId = exchange.getRequest().getHeaders().getFirst("trace-id");
        if (traceId != null) return traceId;
        return null;
    }
}
