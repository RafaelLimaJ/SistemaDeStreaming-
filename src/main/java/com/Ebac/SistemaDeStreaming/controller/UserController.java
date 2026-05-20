package com.Ebac.SistemaDeStreaming.controller;

import com.Ebac.SistemaDeStreaming.dto.PlanMigrationRequestDTO;
import com.Ebac.SistemaDeStreaming.dto.UserRequestDTO;
import com.Ebac.SistemaDeStreaming.dto.UserResponseDTO;
import com.Ebac.SistemaDeStreaming.model.User;
import com.Ebac.SistemaDeStreaming.service.PlanService;
import com.Ebac.SistemaDeStreaming.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final PlanService planService;

    @Autowired
    public UserController(UserService userService, PlanService planService) {
        this.userService = userService;
        this.planService = planService;
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO dto) {
        User user = userService.createUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponseDTO(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(new UserResponseDTO(user));
    }

    @GetMapping("/subscriber/{subscriberId}/linked")
    public ResponseEntity<List<UserResponseDTO>> getLinkedUsers(@PathVariable Long subscriberId) {
        List<User> linked = userService.getLinkedUsers(subscriberId);
        List<UserResponseDTO> response = linked.stream()
                .map(UserResponseDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            @RequestParam Long requestingUserId) {
        userService.deleteUser(id, requestingUserId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/allow-adult")
    public ResponseEntity<UserResponseDTO> setAllowAdultContent(
            @PathVariable Long id,
            @RequestParam Long subscriberId,
            @RequestParam boolean allowed) {
        User user = userService.setAllowAdultContent(id, subscriberId, allowed);
        return ResponseEntity.ok(new UserResponseDTO(user));
    }

    @PutMapping("/subscriber/{subscriberId}/plan")
    public ResponseEntity<UserResponseDTO> migratePlan(
            @PathVariable Long subscriberId,
            @Valid @RequestBody PlanMigrationRequestDTO dto) {
        User subscriber = planService.migratePlan(subscriberId, dto.getPlan());
        return ResponseEntity.ok(new UserResponseDTO(subscriber));
    }
}
