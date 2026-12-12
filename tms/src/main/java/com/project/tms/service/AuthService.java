package com.project.tms.service;

import com.project.tms.request.AuthRequest;
import com.project.tms.request.RegisterRequest;

public interface AuthService {

    String getToken(AuthRequest authRequest);

    void register(RegisterRequest registerRequest);
}
