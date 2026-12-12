package com.project.tms.request;

import com.project.tms.constant.ValidationConst;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    // Matches tms_users.username VARCHAR(50)
    @NotBlank(message = ValidationConst.USERNAME_IS_REQUIRED)
    @Size(min = 3, max = 50, message = ValidationConst.USERNAME_LENGTH)
    @Pattern(regexp = "^[A-Za-z0-9._-]*$", message = ValidationConst.USERNAME_PATTERN)
    private String username;

    // BCrypt only uses the first 72 bytes of a password, so longer ones are refused
    @NotBlank(message = ValidationConst.PASSWORD_IS_REQUIRED)
    @Size(min = 8, max = 72, message = ValidationConst.PASSWORD_LENGTH)
    private String password;

}
