package com.sampati.SpringEcom.dto;

import com.sampati.SpringEcom.model.Role;
import lombok.Data;

@Data
public class UserSignupRequest {
    private String name;
    private String email;
    private String phone;
    private String password;
    private Role role;
}

