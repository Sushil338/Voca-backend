package com.voice.Voca.DTO;

import lombok.Getter;
import lombok.Setter;
import java.util.Set;

@Getter
@Setter
public class AdminRegisterRequest {
    private String name;
    private String email;
    private String password;
    private Set<String> adminTypes;
    private Set<Long> hostelIds;
    private Set<Long> departmentIds;
}