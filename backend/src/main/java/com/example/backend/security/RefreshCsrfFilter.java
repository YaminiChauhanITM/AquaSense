package com.example.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RefreshCsrfFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path=request.getRequestURI();
        if (path.endsWith("/api/auth/refresh") || path.endsWith("/api/auth/logout")) {
            if (findCookie(request,"refresh_token")==null) {
                chain.doFilter(request,response);
                return;
            }
            String csrfHeader=request.getHeader("X-XSRF-TOKEN");
            String csrfCookie=findCookie(request,"XSRF-TOKEN");
            if (csrfHeader==null || csrfCookie==null || !csrfHeader.equals(csrfCookie)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,"CSRF validation failed");
                return;
            }
        }
        chain.doFilter(request,response);
    }

    private String findCookie(HttpServletRequest request,String name){
        if(request.getCookies()==null)return null;
        for(Cookie cookie:request.getCookies())if(name.equals(cookie.getName()))return cookie.getValue();
        return null;
    }
}
