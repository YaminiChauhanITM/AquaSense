package com.example.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private final Map<String, Window> windows=new ConcurrentHashMap<>();
    private static final int LIMIT=60;

    @Override
    protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)
            throws ServletException,IOException {
        if(request.getRequestURI().startsWith("/api/auth/login")||request.getRequestURI().startsWith("/api/auth/forgot-password")){
            String key=request.getRemoteAddr()+":"+request.getRequestURI();
            Window window=windows.computeIfAbsent(key,k->new Window());
            synchronized(window){
                long now=System.currentTimeMillis();
                if(now-window.start>=60000){window.start=now;window.count.set(0);}
                if(window.count.incrementAndGet()>LIMIT){response.sendError(429,"Too many requests");return;}
            }
        }
        chain.doFilter(request,response);
    }

    private static class Window{long start=System.currentTimeMillis();AtomicInteger count=new AtomicInteger();}
}
