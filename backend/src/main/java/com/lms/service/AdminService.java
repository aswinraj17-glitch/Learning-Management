package com.lms.service;

import com.lms.dto.AdminStatsDto;
import com.lms.dto.UserSummaryDto;
import com.lms.entity.Role;
import com.lms.entity.User;
import com.lms.exception.BadRequestException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.RoleRepository;
import com.lms.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public AdminService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    public List<UserSummaryDto> getAllUsers(String roleFilter) {
        List<User> users = (roleFilter != null && !roleFilter.isBlank())
                ? userRepository.findByRoleName(roleFilter.trim().toUpperCase())
                : userRepository.findAll();

        return users.stream().map(this::toDto).toList();
    }

    public UserSummaryDto toggleUserActive(Long userId, String currentAdminEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getEmail().equalsIgnoreCase(currentAdminEmail)) {
            throw new BadRequestException("You cannot deactivate your own admin account");
        }

        user.setActive(!user.isActive());
        return toDto(userRepository.save(user));
    }

    public UserSummaryDto updateUserRole(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Role role = roleRepository.findByName(roleName.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        user.setRole(role);
        return toDto(userRepository.save(user));
    }

    public AdminStatsDto getPlatformStats() {
        return new AdminStatsDto(
                userRepository.count(),
                userRepository.countByActiveTrue(),
                userRepository.countByRoleName("ROLE_INSTRUCTOR"),
                userRepository.countByRoleName("ROLE_LEARNER"),
                userRepository.countByRoleName("ROLE_EVALUATOR")
        );
    }

    private UserSummaryDto toDto(User user) {
        return new UserSummaryDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().getName(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
