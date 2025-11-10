package com.expensetracker.authService.services;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.expensetracker.authService.entities.RefreshTokens;
import com.expensetracker.authService.entities.UserInfo;
import com.expensetracker.authService.repository.RefreshTokenRepo;
import com.expensetracker.authService.repository.UserRepository;

@Service
public class RefreshTokenService {

	@Autowired
	RefreshTokenRepo refreshTokenRepo;
	
	@Autowired
	UserRepository userRepo;
	
	public RefreshTokens createRefreshToken(String username) {
		UserInfo userInfoExtracted= userRepo.findByUsername(username);
		RefreshTokens refreshToken=RefreshTokens.builder()
										.userInfo(userInfoExtracted)
										.token(UUID.randomUUID().toString())
										.expiryDate(Instant.now().plusMillis(600000))
										.build();
		return refreshTokenRepo.save(refreshToken);
	}
	
	public RefreshTokens verifyExpiration(RefreshTokens token) {
		if(token.getExpiryDate().compareTo(Instant.now())<0) {
			refreshTokenRepo.delete(token);
			throw new RuntimeException(token.getToken()+" RefreshToken is expired, login again");
		}
		return token;
	}
	
	public Optional<RefreshTokens> findByToken(String token){
		return refreshTokenRepo.findByToken(token);
	}
}
