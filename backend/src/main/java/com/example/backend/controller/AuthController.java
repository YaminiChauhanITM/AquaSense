package com.example.backend.controller;

import com.example.backend.dto.AuthDtos;
import com.example.backend.dto.UserResponse;
import com.example.backend.service.AuthService;
import com.example.backend.service.impl.AuthServiceImpl;
import com.example.backend.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Value;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final AuthServiceImpl authServiceImpl;
    private final UserRepository userRepository;
    private final boolean secureCookie;
    private final long refreshDays;
    private final String cookieSameSite;
    public AuthController(AuthService authService, AuthServiceImpl authServiceImpl, UserRepository userRepository,
                          @Value("${app.auth.cookie.secure:false}") boolean secureCookie,
                          @Value("${app.jwt.refresh-days:7}") long refreshDays,
                          @Value("${app.auth.cookie.same-site:Strict}") String cookieSameSite){
        if (refreshDays <= 0) throw new IllegalArgumentException("Refresh token lifetime must be positive");
        if (!"Strict".equalsIgnoreCase(cookieSameSite) && !"Lax".equalsIgnoreCase(cookieSameSite)
                && !"None".equalsIgnoreCase(cookieSameSite)) {
            throw new IllegalArgumentException("Cookie SameSite setting must be Strict, Lax, or None");
        }
        if ("None".equalsIgnoreCase(cookieSameSite) && !secureCookie) {
            throw new IllegalArgumentException("SameSite=None requires secure cookies");
        }
        this.authService=authService; this.authServiceImpl=authServiceImpl; this.userRepository=userRepository;
        this.secureCookie=secureCookie; this.refreshDays=refreshDays; this.cookieSameSite=cookieSameSite;
    }

    @PostMapping("/register")
    @Operation(summary="Register a citizen",description="Creates a CITIZEN account and returns an access token.")
    public ResponseEntity<AuthDtos.AuthResponse> register(@RequestBody AuthDtos.RegisterRequest request,HttpServletResponse response) {
        AuthDtos.AuthResponse auth=authService.register(request);
        setRefreshCookie(response, authServiceImpl.createRefreshToken(userRepository.findByUsername(auth.getUser().getUsername()).orElseThrow()));
        return ResponseEntity.ok(auth);
    }
    @PostMapping("/login")
    public ResponseEntity<AuthDtos.AuthResponse> login(@RequestBody AuthDtos.LoginRequest request,HttpServletResponse response) {
        AuthDtos.AuthResponse auth=authService.login(request);
        setRefreshCookie(response, authServiceImpl.createRefreshToken(userRepository.findByUsername(request.getUsername()).orElseThrow()));
        return ResponseEntity.ok(auth);
    }
    @PostMapping("/refresh")
    public ResponseEntity<AuthDtos.AuthResponse> refresh(HttpServletRequest request,HttpServletResponse response) {
        String token=findRefreshCookie(request);
        if (token == null || token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        AuthDtos.AuthResponse auth=authService.refresh(token);
        setRefreshCookie(response, authServiceImpl.createRefreshToken(userRepository.findByUsername(auth.getUser().getUsername()).orElseThrow()));
        return ResponseEntity.ok(auth);
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request,HttpServletResponse response){
        authService.logout(findRefreshCookie(request)); clearRefreshCookie(response); return ResponseEntity.noContent().build();
    }
    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> csrf(HttpServletRequest request, HttpServletResponse response) {
        String csrfToken = findCookie(request, "XSRF-TOKEN");
        if (csrfToken == null || csrfToken.isBlank()) csrfToken = setCsrfCookie(response);
        return ResponseEntity.ok(Map.of("csrfToken", csrfToken));
    }
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgot(@RequestBody AuthDtos.ForgotPasswordRequest request){authService.forgotPassword(request); return ResponseEntity.noContent().build();}
    @PostMapping("/reset-password")
    public ResponseEntity<Void> reset(@RequestBody AuthDtos.ResetPasswordRequest request){authService.resetPassword(request); return ResponseEntity.noContent().build();}
    @GetMapping("/me")
    public UserResponse me(Authentication authentication){return authService.me(authentication.getName());}

    private void setRefreshCookie(HttpServletResponse response,String token){
        ResponseCookie cookie=ResponseCookie.from("refresh_token",token).httpOnly(true).secure(secureCookie)
                .sameSite(cookieSameSite).path("/api/auth").maxAge(Duration.ofDays(refreshDays)).build();
        response.addHeader(HttpHeaders.SET_COOKIE,cookie.toString());
        setCsrfCookie(response);
    }
    private String setCsrfCookie(HttpServletResponse response) {
        String csrf=java.util.UUID.randomUUID().toString();
        ResponseCookie csrfCookie=ResponseCookie.from("XSRF-TOKEN",csrf).httpOnly(false).secure(secureCookie)
                .sameSite(cookieSameSite).path("/").maxAge(Duration.ofDays(refreshDays)).build();
        response.addHeader(HttpHeaders.SET_COOKIE,csrfCookie.toString());
        return csrf;
    }
    private void clearRefreshCookie(HttpServletResponse response){
        ResponseCookie refresh=ResponseCookie.from("refresh_token","").httpOnly(true).secure(secureCookie)
                .sameSite(cookieSameSite).path("/api/auth").maxAge(0).build();
        ResponseCookie csrf=ResponseCookie.from("XSRF-TOKEN","").httpOnly(false).secure(secureCookie)
                .sameSite(cookieSameSite).path("/").maxAge(0).build();
        response.addHeader(HttpHeaders.SET_COOKIE,refresh.toString());
        response.addHeader(HttpHeaders.SET_COOKIE,csrf.toString());
    }
    private String findRefreshCookie(HttpServletRequest request){return findCookie(request,"refresh_token");}
    private String findCookie(HttpServletRequest request,String name){if(request.getCookies()==null)return null;for(Cookie c:request.getCookies())if(name.equals(c.getName()))return c.getValue();return null;}
}
