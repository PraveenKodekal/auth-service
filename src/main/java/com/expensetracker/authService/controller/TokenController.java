package com.expensetracker.authService.controller;

import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.expensetracker.authService.entities.RefreshTokens;
import com.expensetracker.authService.requests.AuthRequest;
import com.expensetracker.authService.requests.RefreshTokenRequest;
import com.expensetracker.authService.response.JwtResponse;
import com.expensetracker.authService.services.JwtService;
import com.expensetracker.authService.services.RefreshTokenService;

@Controller
public class TokenController {
	
	@Autowired
	private AuthenticationManager authenticationManager;
	
	@Autowired
	private RefreshTokenService refreshTokenService;
	
	@Autowired
	private JwtService jwtService;
	
	@PostMapping("/auth/v1/login")
	public ResponseEntity AuthenticateAndGetToken(@RequestBody AuthRequest authRequest ) {
		System.out.println("Login authentication Started");
		Authentication authentication=authenticationManager.authenticate(
															new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));
		
		if(authentication.isAuthenticated()){
			RefreshTokens refreshToken=refreshTokenService.createRefreshToken(authRequest.getUsername());
			return new ResponseEntity<>(JwtResponse.builder()
										.accessToken(jwtService.generateToken(authRequest.getUsername()))
										.token(refreshToken.getToken())
										.build(), HttpStatus.OK);
		}else {
			System.out.println("Login Auth failed..!");
			return new ResponseEntity<>("Exception in User SErvice " , HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}
	
	@PostMapping("/auth/v1/refreshToken")
	public JwtResponse refreshToken(@RequestBody RefreshTokenRequest refreshTokenDto) {
		System.out.println(refreshTokenDto.getToken());
		return refreshTokenService.findByToken(refreshTokenDto.getToken())
									.map(refreshTokenService::verifyExpiration)		
									.map(RefreshTokens::getUserInfo)
									.map(userInfo -> {
										String accessToken=jwtService.generateToken(userInfo.getUsername());
										
										return JwtResponse.builder()
												.accessToken(accessToken)
												.token(refreshTokenDto.getToken()).build();
									}).orElseThrow(()-> new RuntimeException(" RefreshToken is not in DB"));
	}
	
}
