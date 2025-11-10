package com.expensetracker.authService.services;

import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.expensetracker.authService.entities.UserInfo;
import com.expensetracker.authService.eventProducer.UserInfoProducer;
import com.expensetracker.authService.model.UserInfoDto;
import com.expensetracker.authService.repository.RefreshTokenRepo;
import com.expensetracker.authService.repository.UserRepository;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


@Component
@ToString
@AllArgsConstructor
@Data
public class UserDetailsServiceImpl implements UserDetailsService {
	
	@Autowired
	private final UserRepository userRepo;
	
	@Autowired
	private final PasswordEncoder passwordEncoder;
	
	@Autowired
	private final UserInfoProducer userInfoProducer;
	
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		UserInfo user= userRepo.findByUsername(username);
		if(user==null) {
			throw new UsernameNotFoundException(username + " Please SignUp ");
		}
		
		return new CustomUserDetails(user);
	}
	
	
	//signUp
	public UserInfo checkIfUserAlreadyExists(UserInfoDto user) {
		
		return userRepo.findByUsername(user.getUsername());
	}
	
	public Boolean signUpUser(UserInfoDto userDto) {
		System.out.println("pssword : "+ userDto.getPassword());
		userDto.setPassword(passwordEncoder.encode(userDto.getPassword()));
		if(Objects.nonNull(checkIfUserAlreadyExists(userDto))) {
			return false;
		}
		//String userId=UUID.randomUUID().toString();
		UserInfo userInfo= new UserInfo( userDto.getUserId(),userDto.getUsername(),
												userDto.getPassword(),
												new HashSet<>());
												userRepo.save(userInfo);
												System.out.println(userInfo.getUserId()+
														" username "+userInfo.getUsername()+
														" password "+userInfo.getPassword()+
														" Roles "+userInfo.getRoles()
												);
												return true;
											//	userInfoProducer.sendEventToKafka(userDto);
											//	return true;
//		 UserInfo user=new UserInfo(userId.toString(), userDto
//													.getUsername(),
//													userDto
//														.getPassword(),
//														new HashSet<>(),null);
//		return true;
	}


}
