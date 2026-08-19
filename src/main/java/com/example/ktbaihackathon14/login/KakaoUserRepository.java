package com.example.ktbaihackathon14.login;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface KakaoUserRepository extends JpaRepository<KakaoUser, Long> {

    Optional<KakaoUser> findByKakaoId(Long kakaoId);
}
