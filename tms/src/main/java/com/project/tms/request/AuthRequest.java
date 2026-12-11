package com.project.tms.request;

import com.project.tms.constant.ValidationConst;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthRequest {

    @NotBlank(message = ValidationConst.USERNAME_IS_REQUIRED)
    private String username;

    @NotBlank(message = ValidationConst.PASSWORD_IS_REQUIRED)
    private String password;

}
