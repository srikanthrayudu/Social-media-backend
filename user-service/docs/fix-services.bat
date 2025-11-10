@echo off
echo Creating missing service files...

echo Creating AccountService.java...
(
echo package com.pm.userservice.application.service;
echo.
echo import com.pm.userservice.infrastructure.exception.NotFoundException;
echo import com.pm.userservice.domain.user.User;
echo import com.pm.userservice.infrastructure.repository.UserRepository;
echo import org.springframework.dao.DataIntegrityViolationException;
echo import org.springframework.stereotype.Service;
echo import org.springframework.transaction.annotation.Transactional;
echo.
echo @Service
echo public class AccountService {
echo.
echo     private final UserRepository userRepository;
echo.
echo     public AccountService^(UserRepository userRepository^) {
echo         this.userRepository = userRepository;
echo     }
echo.
echo     @Transactional
echo     public AccountResponse create^(AccountCreateRequest request^) {
echo         userRepository.findByEmail^(request.email^).ifPresent^(u -^> {
echo             throw new DataIntegrityViolationException^("Email already in use"^);
echo         }^);
echo         userRepository.findByUsername^(request.username^).ifPresent^(u -^> {
echo             throw new DataIntegrityViolationException^("Username already in use"^);
echo         }^);
echo         User user = new User^(^);
echo         user.setName^(request.name^);
echo         user.setEmail^(request.email^);
echo         user.setUsername^(request.username^);
echo         user.setAvatarUrl^(request.avatarUrl^);
echo         user.setDemoUser^(request.demoUser != null ? request.demoUser : false^);
echo         User saved = userRepository.save^(user^);
echo         return toResponse^(saved^);
echo     }
echo.
echo     private AccountResponse toResponse^(User user^) {
echo         return new AccountResponse^(user.getId^(^), user.getName^(^), user.getEmail^(^), user.getUsername^(^), user.getAvatarUrl^(^), user.isDemoUser^(^), user.getCreatedAt^(^), user.getUpdatedAt^(^)^);
echo     }
echo.
echo     public record AccountResponse^(Long id, String name, String email, String username, String avatarUrl, boolean demoUser, java.time.Instant createdAt, java.time.Instant updatedAt^) {}
echo     public static class AccountCreateRequest { public String name; public String email; public String username; public String avatarUrl; public Boolean demoUser; }
echo     public static class AccountUpdateRequest { public String email; public Boolean demoUser; }
echo }
) > src\main\java\com\pm\userservice\application\service\AccountService.java

echo Done! Please run: mvnw clean compile

