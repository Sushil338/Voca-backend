package com.voice.Voca.Services;

import com.voice.Voca.DTO.AdminRegisterRequest;
import com.voice.Voca.DTO.StudentRegisterRequest;
import com.voice.Voca.Models.*;
import com.voice.Voca.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final HostelRepository hostelRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerStudent(StudentRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }

        if (request.getHostelId() == null || request.getDepartmentId() == null) {
            throw new RuntimeException("Student registration requires both hostel and department.");
        }

        Role studentRole = roleRepository.findByRoleName(RoleName.STUDENT)
                .orElseThrow(() -> new RuntimeException("Role STUDENT not initialized in DB"));

        Hostel hostel = hostelRepository.findById(request.getHostelId())
                .orElseThrow(() -> new RuntimeException("Hostel not found"));

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        User student = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .createdAt(LocalDateTime.now())
                .studentHostel(hostel)
                .studentDepartment(department)
                .roles(new HashSet<>())
                .build();

        student.getRoles().add(studentRole);

        return userRepository.save(student);
    }

    @Transactional
    public User registerAdmin(AdminRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }

        if (request.getAdminTypes() == null || request.getAdminTypes().isEmpty()) {
            throw new RuntimeException("Select at least one admin type.");
        }

        User admin = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .createdAt(LocalDateTime.now())
                .roles(new HashSet<>())
                .managedHostels(new HashSet<>())
                .managedDepartments(new HashSet<>())
                .build();

        for (String type : request.getAdminTypes()) {
            try {
                RoleName roleName = RoleName.valueOf(type.toUpperCase());
                Role role = roleRepository.findByRoleName(roleName)
                        .orElseThrow(() -> new RuntimeException("Role " + roleName + " not initialized in DB"));

                admin.getRoles().add(role);

                if (roleName == RoleName.HOSTEL_ADMIN && request.getHostelIds() != null) {
                    for (Long hostelId : request.getHostelIds()) {
                        Hostel hostel = hostelRepository.findById(hostelId)
                                .orElseThrow(() -> new RuntimeException("Hostel ID " + hostelId + " not found"));
                        admin.getManagedHostels().add(hostel);
                    }
                }

                if (roleName == RoleName.DEPARTMENT_ADMIN && request.getDepartmentIds() != null) {
                    for (Long deptId : request.getDepartmentIds()) {
                        Department dept = departmentRepository.findById(deptId)
                                .orElseThrow(() -> new RuntimeException("Department ID " + deptId + " not found"));
                        admin.getManagedDepartments().add(dept);
                    }
                }

            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid Admin Type selected: " + type);
            }
        }

        if (request.getAdminTypes().contains("HOSTEL_ADMIN") && admin.getManagedHostels().isEmpty()) {
            throw new RuntimeException("Select at least one hostel for hostel admin.");
        }
        if (request.getAdminTypes().contains("DEPARTMENT_ADMIN") && admin.getManagedDepartments().isEmpty()) {
            throw new RuntimeException("Select at least one department for department admin.");
        }

        return userRepository.save(admin);
    }
}
