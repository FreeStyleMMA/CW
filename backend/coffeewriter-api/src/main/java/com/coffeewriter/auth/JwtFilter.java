package com.coffeewriter.auth;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
@Slf4j
public class JwtFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;

    public JwtFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        

      
        try {
        	String token = jwtProvider.resolveToken(request);
            if (token != null && jwtProvider.validateToken(token)) {
                Authentication authentication =
                        jwtProvider.getAuthentication(token);

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(authentication);
            }
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            
            log.warn("JWT authentication failed: URI={}, reason={}",
                    request.getRequestURI(),
                    e.getClass().getSimpleName());
        }

   
        // 5. 다음 필터로 진행
        filterChain.doFilter(request, response);
    }
}