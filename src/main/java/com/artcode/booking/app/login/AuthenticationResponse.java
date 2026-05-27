package com.artcode.booking.app.login;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationResponse {

	String accessToken;

	String guestToken;

	UUID id;

	String name;

}
