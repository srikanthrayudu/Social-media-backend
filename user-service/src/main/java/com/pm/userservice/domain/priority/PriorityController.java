package com.pm.userservice.domain.priority;

import com.pm.userservice.application.dto.UserDtos;
import com.pm.userservice.application.service.PriorityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/users/{userId}/priority")
@Tag(name = "Priority", description = "User priority list management APIs")
public class PriorityController {

    private final PriorityService priorityService;

    public PriorityController(PriorityService priorityService) {
        this.priorityService = priorityService;
    }

    @GetMapping
    @Operation(summary = "Get user priority list", description = "Get ordered list of user's category priorities")
    public UserDtos.PriorityResponse getPriority(@PathVariable Long userId) {
        return priorityService.get(userId);
    }

    @PutMapping
    @Operation(summary = "Update user priority list", description = "Update the user's category priorities")
    public UserDtos.PriorityResponse updatePriority(
            @PathVariable Long userId,
            @RequestBody UserDtos.UpdatePriorityRequest request) {
        return priorityService.put(userId, request);
    }
}

