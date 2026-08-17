package org.example.milktea.service;

import org.example.milktea.dto.LoginRequest;
import org.example.milktea.dto.RegisterRequest;
import org.example.milktea.dto.TokenResponse;
import org.example.milktea.entity.User;
import org.example.milktea.repository.UserRepository;
import org.example.milktea.security.JwtService;
import org.example.milktea.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager
            authenticationManager;

    private final JwtService jwtService;


    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {

        this.userRepository =
                userRepository;

        this.passwordEncoder =
                passwordEncoder;

        this.authenticationManager =
                authenticationManager;

        this.jwtService =
                jwtService;
    }


    // =============================
    // REGISTER
    // =============================

    @Transactional
    public User register(
            RegisterRequest request
    ) {

        String email =
                request.email()
                        .trim()
                        .toLowerCase();


        if (userRepository
                .existsByEmail(email)) {

            throw new IllegalArgumentException(
                    "Email đã tồn tại"
            );
        }


        User user = new User();

        user.setPhone(
                request.phone().trim()
        );

        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(
                        request.password()
                )
        );

        user.setRole(
                "ROLE_CUSTOMER"
        );


        return userRepository.save(user);
    }


    // =============================
    // LOGIN
    // =============================

    public TokenResponse login(LoginRequest request) {

        System.out.println(
                "===== LOGIN EMAIL: "
                        + request.email()
                        + " ====="
        );

        User user = userRepository
                .findByEmail(request.email())
                .orElse(null);

        if (user == null) {

            System.out.println(
                    "===== USER KHONG TON TAI ====="
            );

        } else {

            System.out.println(
                    "===== USER FOUND ====="
            );

            System.out.println(
                    "ROLE = " + user.getRole()
            );

            System.out.println(
                    "PASSWORD DB = "
                            + user.getPassword()
            );

            boolean matches =
                    passwordEncoder.matches(
                            request.password(),
                            user.getPassword()
                    );

            System.out.println(
                    "PASSWORD MATCH = "
                            + matches
            );
        }


        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.email(),
                                request.password()
                        )
                );

        UserPrincipal principal =
                (UserPrincipal)
                        authentication.getPrincipal();

        String accessToken =
                jwtService.generateAccessToken(
                        principal
                );

        String refreshToken =
                jwtService.generateRefreshToken(
                        principal
                );

        return new TokenResponse(
                accessToken,
                refreshToken,
                "Bearer"
        );
    }
}
