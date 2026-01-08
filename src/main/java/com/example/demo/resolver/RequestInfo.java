package com.example.demo.resolver;

import lombok.*;

/**
 * 요청 정보를 담는 DTO
 * ArgumentResolver에 의해 생성되어 컨트롤러에 주입됨
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class RequestInfo {
    private String method;           // HTTP 메서드 (GET, POST, etc.)
    private String uri;              // 요청 URI
    private String clientIp;         // 클라이언트 IP
    private String userAgent;        // User-Agent 헤더
    private String timestamp;        // 요청 시각
}
