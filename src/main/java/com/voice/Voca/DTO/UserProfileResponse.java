package com.voice.Voca.DTO;

import com.voice.Voca.Models.Department;
import com.voice.Voca.Models.Hostel;
import com.voice.Voca.Models.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Long id;
    private String name;
    private String email;
    private List<String> roles;
    private Hostel studentHostel;
    private Department studentDepartment;
    private List<Hostel> managedHostels;
    private List<Department> managedDepartments;

    public static UserProfileResponse from(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .roles(user.getRoles().stream().map(r -> "ROLE_" + r.getRoleName().name()).toList())
                .studentHostel(user.getStudentHostel())
                .studentDepartment(user.getStudentDepartment())
                .managedHostels(user.getManagedHostels().stream().toList())
                .managedDepartments(user.getManagedDepartments().stream().toList())
                .build();
    }
}
