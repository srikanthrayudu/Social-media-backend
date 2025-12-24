package com.pm.authservice.domain;

/**
 * Sealed interface representing different credential types.
 * Enables type-safe credential handling and pattern matching.
 */
public sealed interface Credential {

    /**
     * Traditional username/password credential.
     */
    record PasswordCredential(
            String username,
            String password) implements Credential {
    }

    /**
     * WebAuthn passkey credential.
     */
    record PasskeyCredential(
            String credentialId,
            byte[] publicKey,
            long signCount) implements Credential {
    }

    /**
     * Email-based credential with verification code.
     */
    record EmailCredential(
            String email,
            String verificationCode) implements Credential {
    }
}
