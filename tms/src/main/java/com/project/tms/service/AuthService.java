package com.project.tms.service;

import com.project.tms.request.AuthRequest;

public interface AuthService {

    String getToken(AuthRequest authRequest);
}
