package com.artcode.booking.app.login;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChangePasswordRequest {
	
	private String newPassword;
	
	private String oldPassword;
	
	private UUID id;
	
	@Override
	public String toString() {
		return "ChangePasswordRequest { \"oldPassword\"=" + oldPassword + ", \"id\"=" + id + ", \"newPassword\"="
				+ newPassword + "}";
	}

}
