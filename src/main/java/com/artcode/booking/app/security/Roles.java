package com.artcode.booking.app.security;

import org.springframework.security.core.GrantedAuthority;

public enum Roles implements GrantedAuthority {
	ROLE_ADMIN, ROLE_USER,ROLE_STAFF;

	  public String getAuthority() {
	    return name();
	  }
}
