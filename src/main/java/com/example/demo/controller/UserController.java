package com.example.demo.controller;

import com.example.demo.dto.UserCreateRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.resolver.RequestInfo;
import com.example.demo.resolver.CurrentRequestInfo;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * [6단계: Controller]
 * - HandlerAdapter에 의해 메서드가 호출됨
 * - ArgumentResolver가 파라미터를 바인딩
 * - Service 계층 호출
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    /**
     * GET /api/users - 모든 사용자 조회
     * @param requestInfo ArgumentResolver에 의해 주입되는 요청 정보
     */
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @CurrentRequestInfo RequestInfo requestInfo) {

        log.debug("━━━━━ [6단계: Controller] getAllUsers() 호출됨 ━━━━━");
        log.debug("→ ArgumentResolver가 주입한 요청 정보: {}", requestInfo);
        log.debug("→ Service 계층 호출 시작");

        List<UserResponse> users = userService.getAllUsers();

        log.debug("← Service에서 {} 건의 데이터 반환받음", users.size());
        log.debug("→ ResponseEntity 생성 (HTTP 200 OK)");
        log.debug("━━━━━ [6단계: Controller] getAllUsers() 종료 ━━━━━\n");

        return ResponseEntity.ok(users);
    }

    /**
     * GET /api/users/{id} - 특정 사용자 조회
     * @param id PathVariable로 전달된 사용자 ID
     * @param requestInfo ArgumentResolver에 의해 주입되는 요청 정보
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id,
            @CurrentRequestInfo RequestInfo requestInfo) {

        log.debug("━━━━━ [6단계: Controller] getUserById({}) 호출됨 ━━━━━", id);
        log.debug("→ PathVariable 바인딩: id = {}", id);
        log.debug("→ ArgumentResolver가 주입한 요청 정보: {}", requestInfo);
        log.debug("→ Service 계층 호출 시작");

        UserResponse user = userService.getUserById(id);

        log.debug("← Service에서 데이터 반환받음: {}", user);
        log.debug("→ ResponseEntity 생성 (HTTP 200 OK)");
        log.debug("━━━━━ [6단계: Controller] getUserById() 종료 ━━━━━\n");

        return ResponseEntity.ok(user);
    }

    /**
     * POST /api/users - 사용자 생성
     * @param request RequestBody로 전달된 사용자 정보
     * @param requestInfo ArgumentResolver에 의해 주입되는 요청 정보
     */
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @RequestBody UserCreateRequest request,
            @CurrentRequestInfo RequestInfo requestInfo) {

        log.debug("━━━━━ [6단계: Controller] createUser() 호출됨 ━━━━━");
        log.debug("→ RequestBody 바인딩 (JSON → 객체): {}", request);
        log.debug("→ ArgumentResolver가 주입한 요청 정보: {}", requestInfo);
        log.debug("→ Service 계층 호출 시작");

        UserResponse createdUser = userService.createUser(request);

        log.debug("← Service에서 생성된 데이터 반환받음: {}", createdUser);
        log.debug("→ ResponseEntity 생성 (HTTP 201 CREATED)");
        log.debug("━━━━━ [6단계: Controller] createUser() 종료 ━━━━━\n");

        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    /**
     * DELETE /api/users/{id} - 사용자 삭제
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            @CurrentRequestInfo RequestInfo requestInfo) {

        log.debug("━━━━━ [6단계: Controller] deleteUser({}) 호출됨 ━━━━━", id);
        log.debug("→ PathVariable 바인딩: id = {}", id);
        log.debug("→ ArgumentResolver가 주입한 요청 정보: {}", requestInfo);
        log.debug("→ Service 계층 호출 시작");

        userService.deleteUser(id);

        log.debug("← Service에서 삭제 완료");
        log.debug("→ ResponseEntity 생성 (HTTP 204 NO CONTENT)");
        log.debug("━━━━━ [6단계: Controller] deleteUser() 종료 ━━━━━\n");

        return ResponseEntity.noContent().build();
    }
}
