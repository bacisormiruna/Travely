package com.travely.auth.security.ratelimit;

import com.travely.auth.exceptions.TooManyRequestsException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Map<String, RateLimitRule> RULES = Map.of(
            "/api/auth/login", RateLimitRule.LOGIN_PER_IP,
            "/api/auth/login/2fa", RateLimitRule.MFA_PER_IP,
            "/api/auth/register", RateLimitRule.REGISTER_PER_IP,
            "/api/auth/forgot-password", RateLimitRule.FORGOT_PASSWORD_PER_IP,
            "/api/auth/refresh", RateLimitRule.REFRESH_PER_IP
    );

    private final RateLimiter rateLimiter;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equalsIgnoreCase(request.getMethod())
                || !RULES.containsKey(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        RateLimitRule rule = RULES.get(request.getRequestURI());
        String clientIp = request.getRemoteAddr();

        try {
            rateLimiter.consume(rule, clientIp);
        } catch (TooManyRequestsException ex) {
            log.warn("Rate limit '{}' exceeded for IP {}", rule.name(), clientIp);
            writeTooManyRequests(request, response, ex);
            return;
        }

        chain.doFilter(request, response);
    }

    private void writeTooManyRequests(HttpServletRequest request,
                                      HttpServletResponse response,
                                      TooManyRequestsException ex) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfterSeconds()));
        response.setContentType("application/problem+json");
        response.getWriter().write("""
                {"type":"about:blank","title":"Too Many Requests","status":429,\
                "detail":"%s","instance":"%s","retryAfterSeconds":%d}"""
                .formatted(ex.getMessage(), request.getRequestURI(), ex.getRetryAfterSeconds()));
    }
}
