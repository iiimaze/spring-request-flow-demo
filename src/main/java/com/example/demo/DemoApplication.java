package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Spring Boot 애플리케이션 시작점
 */
@SpringBootApplication
public class DemoApplication {

    private static final Logger log = LoggerFactory.getLogger(DemoApplication.class);

    public static void main(String[] args) {
        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════════╗");
        log.info("║   Spring Boot Request Flow Demo Application                   ║");
        log.info("║   Spring Boot에서 API 요청 처리 흐름 학습 프로젝트             ║");
        log.info("╚════════════════════════════════════════════════════════════════╝");
        log.info("\n");

        ConfigurableApplicationContext context = SpringApplication.run(DemoApplication.class, args);

        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════════╗");
        log.info("║   애플리케이션 시작 완료!                                       ║");
        log.info("╠════════════════════════════════════════════════════════════════╣");
        log.info("║   [2단계: WAS] Tomcat 임베디드 서버 구동 완료                   ║");
        log.info("║   [4단계: DispatcherServlet] Front Controller 초기화 완료       ║");
        log.info("╠════════════════════════════════════════════════════════════════╣");
        log.info("║   API 엔드포인트:                                               ║");
        log.info("║   • GET    http://localhost:8080/api/users                     ║");
        log.info("║   • GET    http://localhost:8080/api/users/{id}                ║");
        log.info("║   • POST   http://localhost:8080/api/users                     ║");
        log.info("║   • DELETE http://localhost:8080/api/users/{id}                ║");
        log.info("╠════════════════════════════════════════════════════════════════╣");
        log.info("║   H2 Console: http://localhost:8080/h2-console                 ║");
        log.info("║   JDBC URL: jdbc:h2:mem:testdb                                 ║");
        log.info("╚════════════════════════════════════════════════════════════════╝");
        log.info("\n");
    }
}
