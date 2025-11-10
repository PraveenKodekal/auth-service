package com.expensetracker.authService.Serializer;

import java.util.Map;

import org.apache.kafka.common.serialization.Serializer;

import com.expensetracker.authService.model.UserInfoDto;
import com.fasterxml.jackson.databind.ObjectMapper;

public class UserInfoSerializer implements Serializer<UserInfoDto> {	
	@Override
	public void configure(Map<String, ?> map, boolean b) {
		
	}

	@Override
	public byte[] serialize(String arg0, UserInfoDto data) {

		byte[] retVal=null;
		ObjectMapper objectMapper= new ObjectMapper();
		try {
			retVal=objectMapper.writeValueAsString(data).getBytes();
		}catch(Exception e) {
			e.printStackTrace();
		}
		return retVal;
	}
	@Override
	public void close() {
		
	}

}
