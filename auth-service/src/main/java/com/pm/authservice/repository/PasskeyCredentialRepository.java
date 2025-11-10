package com.pm.authservice.repository;

import com.pm.authservice.model.PasskeyCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PasskeyCredentialRepository extends JpaRepository<PasskeyCredential, Long> {
    Optional<PasskeyCredential> findByCredentialIdBase64(String credentialIdBase64);
    List<PasskeyCredential> findAllByAuthUserId(Long authUserId);
}
