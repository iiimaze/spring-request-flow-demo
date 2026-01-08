package com.example.demo.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * [3단계: Filter Chain]
 * - 모든 HTTP 요청/응답을 가로채서 처리
 * - DispatcherServlet 이전에 실행됨
 * - 인증, 로깅, 인코딩 등의 전처리/후처리 수행
 */
@Component
@Order(1)  // 여러 Filter가 있을 경우 실행 순서 지정
public class RequestLoggingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("RequestLoggingFilter 초기화됨");
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestTime = LocalDateTime.now().format(formatter);
        String method = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();
        String queryString = httpRequest.getQueryString();
        String fullUrl = queryString != null ? uri + "?" + queryString : uri;

        log.info("\n");
        log.info("╔══════════════════════════════════════════════════════════════");
        log.info("║ [1단계: WAS] HTTP 요청 수신 - {}", requestTime);
        log.info("╠══════════════════════════════════════════════════════════════");
        log.info("║ 요청 메서드: {}", method);
        log.info("║ 요청 URI: {}", fullUrl);
        log.info("║ 클라이언트 IP: {}", httpRequest.getRemoteAddr());
        log.info("║ User-Agent: {}", httpRequest.getHeader("User-Agent"));
        log.info("╚══════════════════════════════════════════════════════════════\n");

        log.debug("━━━━━ [3단계: Filter Chain] RequestLoggingFilter 시작 ━━━━━");
        log.debug("→ 요청 전처리: 로깅, 인증 체크, 인코딩 설정 등");
        log.debug("→ 다음 Filter 또는 DispatcherServlet으로 요청 전달");

        long startTime = System.currentTimeMillis();

        try {
            // 다음 필터 또는 DispatcherServlet으로 요청 전달
            chain.doFilter(request, response);

        } finally {
            long duration = System.currentTimeMillis() - startTime;

            log.debug("← DispatcherServlet에서 응답 반환됨");
            log.debug("→ 응답 후처리 수행");
            log.debug("━━━━━ [3단계: Filter Chain] RequestLoggingFilter 종료 ━━━━━\n");

            log.info("╔══════════════════════════════════════════════════════════════");
            log.info("║ [최종단계: Response] HTTP 응답 완료");
            log.info("╠══════════════════════════════════════════════════════════════");
            log.info("║ 응답 상태 코드: {}", httpResponse.getStatus());
            log.info("║ 처리 시간: {}ms", duration);
            log.info("║ Content-Type: {}", httpResponse.getContentType());
            log.info("╚══════════════════════════════════════════════════════════════\n");
        }
    }

    @Override
    public void destroy() {
        log.info("RequestLoggingFilter 종료됨");
    }
}
