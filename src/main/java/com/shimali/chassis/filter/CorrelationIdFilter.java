package com.shimali.chassis.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * Correlation ID filter — adds a unique request ID to every log line via MDC.
 *
 * If the caller sends an X-Correlation-ID header, it's reused (for tracing
 * across services). Otherwise a new UUID is generated.
 *
 * Usage in Splunk:
 *   index=prod correlationId="abc-123-..."
 * → instantly finds all logs for a single request across all microservices.
 */
@Component
@Order(1)
public class CorrelationIdFilter implements Filter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String MDC_KEY = "correlationId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String correlationId = httpRequest.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        // Add to MDC — all log statements in this thread automatically include it
        MDC.put(MDC_KEY, correlationId);

        // Echo back in the response header for the caller to use
        httpResponse.setHeader(CORRELATION_ID_HEADER, correlationId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY); // Always clean up MDC to avoid thread pool leaks
        }
    }
}
