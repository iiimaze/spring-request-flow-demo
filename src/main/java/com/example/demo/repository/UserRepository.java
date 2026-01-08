package com.example.demo.repository;

import com.example.demo.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 이메일로 사용자 찾기
    Optional<User> findByEmail(String email);

    // 기본 메서드들은 JpaRepository에서 상속받음:
    // - findById(Long id)
    // - findAll()
    // - save(User user)
    // - deleteById(Long id)
}
