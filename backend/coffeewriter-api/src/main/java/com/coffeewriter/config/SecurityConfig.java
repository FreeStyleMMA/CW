package com.coffeewriter.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.coffeewriter.auth.JwtFilter;
import com.coffeewriter.auth.JwtProvider;

@Configuration
@EnableWebSecurity

public class SecurityConfig {

    private final JwtProvider jwtProvider;

    public SecurityConfig(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

	http
	    .csrf(csrf -> csrf.disable())
        .cors(cors -> {})
        
        // Spring Security의 X-Frame-Options 비활성화
        .headers(headers -> headers
            .frameOptions(frame -> frame.disable())
            )

        
	    .authorizeHttpRequests(auth -> auth
    		
	    	//countries와 roasteries 읽기 허용	
			.requestMatchers(
	    		HttpMethod.GET,
	    		"/api/countries/**",
	            "/api/roasteries/**"
    		).permitAll()

    		// recipe 이하는 로그인(권한이 있는)
	        .requestMatchers(
	            "/api/recipe/**"
	        ).authenticated()
	        
	        // Admin 관리 영역. 
	        .requestMatchers(
	            "/api/admin/**",
	            "/api/countries/**",
	            "/api/roasteries/**"
	        ).hasRole("ADMIN")
	        	       
	      //기본 설정 모두 허용
    		.anyRequest().permitAll()
	        )

        .addFilterBefore(
            new JwtFilter(jwtProvider),
            UsernamePasswordAuthenticationFilter.class
        );

    return http.build();
}

@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
}