package com.pm.userservice.domain.user;

import com.pm.userservice.application.dto.UserDtos;
import com.pm.userservice.application.service.PreferencesService;
import com.pm.userservice.application.service.PriorityService;
import com.pm.userservice.application.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@Tag(name = "Users", description = "User profiles, preferences, and category weights APIs")
public class UserController {

    private final UserService userService;
    private final PreferencesService preferencesService;
    private final PriorityService priorityService;

    public UserController(UserService userService, PreferencesService preferencesService, PriorityService priorityService) {
        this.userService = userService;
        this.preferencesService = preferencesService;
        this.priorityService = priorityService;
    }

    @PostMapping
    @Operation(summary = "Create a new user")
    public ResponseEntity<UserDtos.UserResponse> create(@Valid @RequestBody UserDtos.CreateUserRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(req));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user profile by id")
    public UserDtos.UserResponse get(@PathVariable Long id) {
        return userService.get(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user profile fields")
    public UserDtos.UserResponse update(@PathVariable Long id, @Valid @RequestBody UserDtos.UpdateUserRequest req) {
        return userService.update(id, req);
    }

    @GetMapping("/{id}/preferences")
    @Operation(summary = "Get user preferences (auto-created with defaults)")
    public UserDtos.PreferencesResponse getPreferences(@PathVariable Long id) {
        var prefs = preferencesService.get(id);
        return new UserDtos.PreferencesResponse(
            prefs.userId(),
            prefs.language(),
            prefs.notificationsEnabled(),
            prefs.theme(),
            prefs.otherSettingsJson(),
            prefs.updatedAt()
        );
    }

    @PutMapping("/{id}/preferences")
    @Operation(summary = "Update user preferences")
    public UserDtos.PreferencesResponse updatePreferences(@PathVariable Long id, @RequestBody UserDtos.UpdatePreferencesRequest req) {
        var prefsReq = new com.pm.userservice.application.dto.PreferencesRequest(
            req.language,
            req.notificationsEnabled,
            req.theme,
            req.otherSettingsJson,
            null,
            false
        );
        var prefs = preferencesService.update(id, prefsReq);
        return new UserDtos.PreferencesResponse(
            prefs.userId(),
            prefs.language(),
            prefs.notificationsEnabled(),
            prefs.theme(),
            prefs.otherSettingsJson(),
            prefs.updatedAt()
        );
    }

    @GetMapping("/{id}/priority")
    @Operation(summary = "Get user personalization priority list")
    public UserDtos.PriorityResponse getPriority(@PathVariable Long id) {
        return priorityService.get(id);
    }

    @PutMapping("/{id}/priority")
    @Operation(summary = "Replace user personalization priority list")
    public UserDtos.PriorityResponse putPriority(@PathVariable Long id, @RequestBody UserDtos.UpdatePriorityRequest req) {
        return priorityService.put(id, req);
    }

    @GetMapping("/{id}/categories")
    @Operation(summary = "Get category weights for a user (JSONB)")
    public UserDtos.CategoryWeightsResponse getCategories(@PathVariable Long id) {
        return userService.getCategoryWeights(id);
    }

    @PostMapping("/{id}/categories")
    @Operation(summary = "Update or replace category weights for a user (JSONB)")
    public UserDtos.CategoryWeightsResponse postCategories(@PathVariable Long id, @RequestBody UserDtos.UpdateCategoryWeightsRequest req) {
        return userService.updateCategoryWeights(id, req);
    }
}

