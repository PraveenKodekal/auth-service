package com.expensetracker.authService.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import com.expensetracker.authService.entities.RefreshTokens;
import com.expensetracker.authService.entities.UserInfo;

public interface RefreshTokenRepo extends JpaRepository<RefreshTokens, Integer>{

	Optional<RefreshTokens> findByToken(String token_1);
	
	//UserInfo findByUsernameAndPassword(String token);
}
