package com.navatech.workflow.controller.api;

import com.navatech.workflow.dto.UserRequestDto;
import com.navatech.workflow.dto.UserResponseDto;
import com.navatech.workflow.service.AppUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserRestController {

    private final AppUserService userService;

    @GetMapping
    public PagedModel<UserResponseDto> list(
        @RequestParam(required = false) Long enterpriseId,
        @RequestParam(required = false) Boolean enabled,
        @RequestParam(required = false) String search,
        @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return userService.getUsers(enterpriseId, enabled, search, pageable);
    }

    @GetMapping("/{id}")
    public UserResponseDto getOne(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PostMapping
    public ResponseEntity<UserResponseDto> create(@Valid @RequestBody UserRequestDto dto, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(userService.createUserByAdmin(dto, auth.getName()));
    }

    @PutMapping("/{id}")
    public UserResponseDto update(@PathVariable Long id, @Valid @RequestBody UserRequestDto dto, Authentication auth) {
        return userService.updateUserByAdmin(id, dto, auth.getName());
    }

    @PatchMapping("/{id}/enabled")
    public UserResponseDto toggleEnabled(@PathVariable Long id, @RequestParam boolean enabled, Authentication auth) {
        return userService.toggleUserStatus(id, enabled, auth.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
