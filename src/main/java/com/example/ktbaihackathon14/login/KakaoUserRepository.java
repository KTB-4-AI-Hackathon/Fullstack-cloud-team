package com.example.ktbaihackathon14.login;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface KakaoUserRepository extends MongoRepository<KakaoUser, String> {

    Optional<KakaoUser> findByKakaoId(Long kakaoId);
}
