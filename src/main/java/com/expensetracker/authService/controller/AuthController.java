package com.expensetracker.authService.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.expensetracker.authService.entities.RefreshTokens;
import com.expensetracker.authService.model.UserInfoDto;
import com.expensetracker.authService.response.JwtResponse;
import com.expensetracker.authService.services.JwtService;
import com.expensetracker.authService.services.RefreshTokenService;
import com.expensetracker.authService.services.UserDetailsServiceImpl;

import lombok.AllArgsConstructor;

@RestController
public class AuthController {
	
	@Autowired
	private JwtService jwtService;
	
	@Autowired
	private RefreshTokenService refreshTokenService;
	
	@Autowired
	private UserDetailsServiceImpl userDetailsServiceImpl;
	
	
	private static final Logger log=LoggerFactory.getLogger(AuthController.class);
	
	@PostMapping("/auth/v1/signup")
	public ResponseEntity signUp(@RequestBody UserInfoDto userInfoDto) {
		log.debug("SignUp method() Entered");
		try {
			Boolean isSignUped=userDetailsServiceImpl.signUpUser(userInfoDto);
			
			if(Boolean.FALSE.equals(isSignUped)) {
				log.info("Authentication success...");
				return new ResponseEntity<>("Already Exist ", HttpStatus.BAD_REQUEST);
			}
			
			log.debug("RefreshToken Expired..");
			RefreshTokens refreshToken=refreshTokenService.createRefreshToken(userInfoDto.getUsername());
			String jwtToken = jwtService.generateToken(userInfoDto.getUsername());
			return new ResponseEntity<>(JwtResponse.builder().accessToken(jwtToken) 
										.token(refreshToken.getToken()).build(), HttpStatus.OK);
		}catch (Exception e) {
		e.printStackTrace();
		return new ResponseEntity<>("Exception in User Service ", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}
