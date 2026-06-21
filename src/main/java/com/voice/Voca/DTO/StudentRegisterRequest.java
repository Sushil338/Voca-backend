package com.voice.Voca.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentRegisterRequest {
    private String name;
    private String email;
    private String password;
    private Long hostelId;
    private Long departmentId;
}