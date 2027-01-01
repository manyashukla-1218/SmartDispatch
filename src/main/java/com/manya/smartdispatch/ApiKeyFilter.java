package com.manya.smartdispatch;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Requires X-API-Key for write requests when APP_API_KEY is set. */
@Component
public class ApiKeyFilter extends OncePerRequestFilter {
    private final String apiKey;

    public ApiKeyFilter(@Value("${app.api-key:}") String apiKey) { this.apiKey = apiKey; }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        boolean write = !req.getMethod().equals("GET") && !req.getMethod().equals("OPTIONS");
        if (write && !apiKey.isBlank() && !apiKey.equals(req.getHeader("X-API-Key"))) {
            res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or wrong API key");
            return;
        }
        chain.doFilter(req, res);
    }
}
