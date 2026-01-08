package com.example.demo.resolver;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * [5단계: ArgumentResolver]
 * - 컨트롤러 메서드의 파라미터를 자동으로 바인딩
 * - @CurrentRequestInfo 어노테이션이 붙은 파라미터에 RequestInfo 객체를 주입
 */
@Component
public class RequestInfoArgumentResolver implements HandlerMethodArgumentResolver {

    private static final Logger log = LoggerFactory.getLogger(RequestInfoArgumentResolver.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 이 Resolver가 처리할 파라미터인지 판단
     * @CurrentRequestInfo 어노테이션이 붙어있고, RequestInfo 타입이면 true
     */
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        boolean hasAnnotation = parameter.hasParameterAnnotation(CurrentRequestInfo.class);
        boolean isRequestInfoType = RequestInfo.class.isAssignableFrom(parameter.getParameterType());

        log.debug("━━━━━ [5단계: ArgumentResolver] supportsParameter() 체크 ━━━━━");
        log.debug("→ 파라미터: {}", parameter.getParameterName());
        log.debug("→ @CurrentRequestInfo 존재: {}", hasAnnotation);
        log.debug("→ RequestInfo 타입: {}", isRequestInfoType);
        log.debug("→ 처리 가능: {}", hasAnnotation && isRequestInfoType);

        return hasAnnotation && isRequestInfoType;
    }

    /**
     * 실제로 파라미터 값을 생성하여 반환
     * HTTP 요청 정보를 추출하여 RequestInfo 객체를 만듦
     */
    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory) throws Exception {

        log.debug("━━━━━ [5단계: ArgumentResolver] resolveArgument() 시작 ━━━━━");
        log.debug("→ HTTP 요청에서 정보 추출 중...");

        HttpServletRequest request = (HttpServletRequest) webRequest.getNativeRequest();

        RequestInfo requestInfo = RequestInfo.builder()
                .method(request.getMethod())
                .uri(request.getRequestURI())
                .clientIp(request.getRemoteAddr())
                .userAgent(request.getHeader("User-Agent"))
                .timestamp(LocalDateTime.now().format(formatter))
                .build();

        log.debug("← RequestInfo 객체 생성 완료: {}", requestInfo);
        log.debug("→ 컨트롤러 메서드 파라미터에 주입됨");
        log.debug("━━━━━ [5단계: ArgumentResolver] resolveArgument() 종료 ━━━━━\n");

        return requestInfo;
    }
}
