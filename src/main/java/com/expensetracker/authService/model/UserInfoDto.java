package com.expensetracker.authService.model;

import com.expensetracker.authService.entities.UserInfo;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
public class UserInfoDto extends UserInfo {

	private String username;
	private String lastname;
	private String phoneNumber;
	private String email;
}
  