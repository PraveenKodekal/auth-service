package com.expensetracker.authService.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.expensetracker.authService.eventProducer.UserInfoProducer;
import com.expensetracker.authService.repository.UserRepository;
import com.expensetracker.authService.services.UserDetailsServiceImpl;

import lombok.Data;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Data

public class SecurityConfig {
	
	@Autowired
	private final PasswordEncoder passwordEncoder;
	
	@Autowired
	private final UserDetailsServiceImpl userdetails;
	
	@Autowired
	private  final UserInfoProducer userInfoProducer;
	
	
	@Bean
	public UserDetailsService userdetailservice(UserRepository userRepo, PasswordEncoder encoder) {
		return new UserDetailsServiceImpl(userRepo, encoder, userInfoProducer);
	}
	
	@Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {

        return http
                .csrf(AbstractHttpConfigurer::disable).cors(CorsConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/v1/login", "/auth/v1/refreshToken", "/auth/v1/signup").permitAll()
                        .anyRequest().authenticated()
                )
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(Customizer.withDefaults())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .authenticationProvider(authenticationProvider())
                .build();
    }



	
	
//	@Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity,
//                                                   JwtAuthFilter jwtFilter) throws Exception {
//        return httpSecurity
//                .csrf(AbstractHttpConfigurer::disable)
//                .cors(CorsConfigurer::disable)
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/auth/v1/login",
//                                         "/auth/v1/signup",
//                                         "/auth/v1/refreshToken").permitAll()
//                        .anyRequest().authenticated())
//                .exceptionHandling(exception -> exception
//                        .authenticationEntryPoint((request, response, authException) -> {
//                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//                            response.setContentType("application/json");
//                            response.getWriter().write("{\"error\": \"Unauthorized or invalid token\"}");
//                        })
//                )
//                .sessionManagement(sess ->
//                        sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                // remove .httpBasic()
//                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
//                .authenticationProvider(authenticationProvider())
//                .build();
//    }
	
	
	@Bean
	public AuthenticationProvider authenticationProvider() {

		DaoAuthenticationProvider authProvider=new DaoAuthenticationProvider();
		
		authProvider.setUserDetailsService(userdetails);
		authProvider.setPasswordEncoder(passwordEncoder);
		return authProvider;
	}
	
	@Bean
	public AuthenticationManager authManager(AuthenticationConfiguration configure) throws Exception{
		return configure.getAuthenticationManager();
	}

}
