package com.example.demo.service;

import com.example.demo.dto.UserCreateRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    /**
     * [7단계: Service] 모든 사용자 조회
     * @Transactional(readOnly = true): 읽기 전용 트랜잭션
     */
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        log.debug("━━━━━ [7단계: Service] getAllUsers() 시작 ━━━━━");
        log.debug("→ 트랜잭션 시작 (readOnly=true)");
        log.debug("→ Repository 계층으로 데이터 조회 요청");

        List<User> users = userRepository.findAll();

        log.debug("← Repository에서 {} 건의 데이터 반환", users.size());
        log.debug("→ Entity를 DTO로 변환 중...");

        List<UserResponse> responses = users.stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());

        log.debug("← DTO 변환 완료: {} 건", responses.size());
        log.debug("→ 트랜잭션 커밋 및 종료");
        log.debug("━━━━━ [7단계: Service] getAllUsers() 종료 ━━━━━\n");

        return responses;
    }

    /**
     * [7단계: Service] ID로 사용자 조회
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        log.debug("━━━━━ [7단계: Service] getUserById({}) 시작 ━━━━━", id);
        log.debug("→ 트랜잭션 시작 (readOnly=true)");
        log.debug("→ Repository에 ID {} 조회 요청", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("✗ 사용자를 찾을 수 없음: ID {}", id);
                    return new RuntimeException("User not found with id: " + id);
                });

        log.debug("← Repository에서 데이터 반환: {}", user);
        log.debug("→ Entity를 DTO로 변환");

        UserResponse response = UserResponse.from(user);

        log.debug("← DTO 변환 완료");
        log.debug("→ 트랜잭션 커밋 및 종료");
        log.debug("━━━━━ [7단계: Service] getUserById() 종료 ━━━━━\n");

        return response;
    }

    /**
     * [7단계: Service] 사용자 생성
     * @Transactional: 쓰기 트랜잭션
     */
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        log.debug("━━━━━ [7단계: Service] createUser() 시작 ━━━━━");
        log.debug("→ 트랜잭션 시작 (readOnly=false)");
        log.debug("→ 요청 데이터: {}", request);

        // 이메일 중복 체크
        userRepository.findByEmail(request.getEmail())
                .ifPresent(user -> {
                    log.error("✗ 이메일 중복: {}", request.getEmail());
                    throw new RuntimeException("Email already exists: " + request.getEmail());
                });

        // Entity 생성
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .age(request.getAge())
                .build();

        log.debug("→ Repository에 저장 요청: {}", user);

        User savedUser = userRepository.save(user);

        log.debug("← Repository에서 저장된 데이터 반환: {}", savedUser);
        log.debug("→ Entity를 DTO로 변환");

        UserResponse response = UserResponse.from(savedUser);

        log.debug("← DTO 변환 완료");
        log.debug("→ 트랜잭션 커밋 및 종료");
        log.debug("━━━━━ [7단계: Service] createUser() 종료 ━━━━━\n");

        return response;
    }

    /**
     * [7단계: Service] 사용자 삭제
     */
    @Transactional
    public void deleteUser(Long id) {
        log.debug("━━━━━ [7단계: Service] deleteUser({}) 시작 ━━━━━", id);
        log.debug("→ 트랜잭션 시작 (readOnly=false)");

        // 존재 여부 확인
        if (!userRepository.existsById(id)) {
            log.error("✗ 사용자를 찾을 수 없음: ID {}", id);
            throw new RuntimeException("User not found with id: " + id);
        }

        log.debug("→ Repository에 삭제 요청: ID {}", id);

        userRepository.deleteById(id);

        log.debug("← 삭제 완료");
        log.debug("→ 트랜잭션 커밋 및 종료");
        log.debug("━━━━━ [7단계: Service] deleteUser() 종료 ━━━━━\n");
    }
}
