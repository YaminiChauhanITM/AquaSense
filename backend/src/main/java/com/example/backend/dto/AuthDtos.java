package com.example.backend.dto;

public class AuthDtos {
    public static class RegisterRequest {
        private String username,password,fullName,email;
        public String getUsername(){return username;} public void setUsername(String username){this.username=username;}
        public String getPassword(){return password;} public void setPassword(String password){this.password=password;}
        public String getFullName(){return fullName;} public void setFullName(String fullName){this.fullName=fullName;}
        public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    }
    public static class LoginRequest {
        private String username,password;
        public String getUsername(){return username;} public void setUsername(String username){this.username=username;}
        public String getPassword(){return password;} public void setPassword(String password){this.password=password;}
    }
    public static class AuthResponse {
        private String accessToken; private UserResponse user;
        public AuthResponse(){} public AuthResponse(String accessToken,UserResponse user){this.accessToken=accessToken;this.user=user;}
        public String getAccessToken(){return accessToken;} public void setAccessToken(String accessToken){this.accessToken=accessToken;}
        public UserResponse getUser(){return user;} public void setUser(UserResponse user){this.user=user;}
    }
    public static class ForgotPasswordRequest {
        private String username;
        public String getUsername(){return username;} public void setUsername(String username){this.username=username;}
    }
    public static class ResetPasswordRequest {
        private String token,newPassword;
        public String getToken(){return token;} public void setToken(String token){this.token=token;}
        public String getNewPassword(){return newPassword;} public void setNewPassword(String newPassword){this.newPassword=newPassword;}
    }
}
