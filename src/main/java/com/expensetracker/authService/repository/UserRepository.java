package com.expensetracker.authService.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import com.expensetracker.authService.entities.UserInfo;

public interface UserRepository extends JpaRepository<UserInfo, String>{

	public UserInfo findByUsername(String username);
}
