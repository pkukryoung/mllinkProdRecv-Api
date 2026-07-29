package kdjsystem.mllink.config.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * PROPFIND 등 비표준 HTTP 메서드를 Spring Security {@code StrictHttpFirewall} 이전에 차단.
 * 방화벽 예외 → /error 재진입 → ERROR 로그 연쇄를 방지하고 405만 반환.
 */
@Slf4j
public class UnsupportedHttpMethodFilter extends OncePerRequestFilter {

    private static final Set<String> ALLOWED_METHODS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("GET", "HEAD", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"))
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String method = request.getMethod();
        if (!ALLOWED_METHODS.contains(method)) {
            log.debug("Unsupported HTTP method rejected: {} {}", method, request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
