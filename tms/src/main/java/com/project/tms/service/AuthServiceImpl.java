package com.project.tms.service;

import com.project.tms.constant.ValidationConst;
import com.project.tms.entity.UserEntity;
import com.project.tms.exception.UsernameAlreadyExistsException;
import com.project.tms.repository.UserRepository;
import com.project.tms.request.AuthRequest;
import com.project.tms.request.RegisterRequest;
import com.project.tms.util.JwtUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class AuthServiceImpl extends BaseService implements AuthService {

    // Every self-registered account gets this role; the client cannot choose it.
    private static final String DEFAULT_ROLE = "USER";
    private static final int BCRYPT_MAX_PASSWORD_BYTES = 72;

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtUtil jwtUtil,
                           UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Checks the username and password and returns a signed JWT.
     *
     * @throws org.springframework.security.core.AuthenticationException if the credentials are wrong
     */
    @Override
    public String getToken(AuthRequest authRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));
        return jwtUtil.generateToken(authentication.getName());
    }

    /**
     * Creates a new user with a BCrypt-hashed password and the default role.
     *
     * @throws UsernameAlreadyExistsException if the username is taken
     * @throws IllegalArgumentException if the password is longer than BCrypt accepts
     */
    @Override
    public void register(RegisterRequest registerRequest) {
        String username = registerRequest.getUsername();

        // The request limits characters, but multi-byte characters can still pass 72 bytes.
        if (registerRequest.getPassword().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_PASSWORD_BYTES) {
            throw new IllegalArgumentException(ValidationConst.PASSWORD_LENGTH);
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new UsernameAlreadyExistsException(username);
        }

        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole(DEFAULT_ROLE);

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // Two requests registered the same username at once; the UNIQUE constraint stopped the second.
            throw new UsernameAlreadyExistsException(username);
        }
    }
}
