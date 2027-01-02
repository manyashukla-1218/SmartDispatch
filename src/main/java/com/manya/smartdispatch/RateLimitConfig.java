package com.manya.smartdispatch;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Fixed one-minute window, in memory (single instance only). */
@Configuration
public class RateLimitConfig implements WebMvcConfigurer, HandlerInterceptor {
    private final Map<String, Integer> hits = new HashMap<>();
    private long window;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/auth/**", "/api/assistant");
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler)
            throws IOException {
        boolean ai = req.getRequestURI().endsWith("/api/assistant");
        var user = req.getUserPrincipal();
        boolean allowed = ai
                // per user, plus a global cap that protects the LLM quota
                ? allow("ai:" + (user == null ? req.getRemoteAddr() : user.getName()), 5)
                        && allow("ai:all", 20)
                : allow("auth:" + req.getRemoteAddr(), 10);
        if (!allowed) {
            res.setHeader("Retry-After", "60");
            res.sendError(429, "Too many requests, try again in a minute");
        }
        return allowed;
    }

    private synchronized boolean allow(String key, int limit) {
        long now = System.currentTimeMillis() / 60_000;
        if (now != window) {
            window = now;
            hits.clear();
        }
        return hits.merge(key, 1, Integer::sum) <= limit;
    }
}
