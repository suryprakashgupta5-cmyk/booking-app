package com.artcode.booking.app.security;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.artcode.booking.app.constant.TypeConstant;
import com.artcode.booking.app.user.User;
import com.artcode.booking.app.user.UserRepository;

import jakarta.transaction.Transactional;
@Service
@Transactional
public class UsersService implements UserDetailsService {

	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		if(username.contains("@") ) {
			Optional<User>user = null;
			 user = userRepository.findByEmailAndTypeAndIsDeleted(username, TypeConstant.USER.value(), false);

			if (user.isEmpty()) {
			    user = userRepository.findByEmailAndTypeAndIsDeleted(username, TypeConstant.ADMIN.value(), false);
			}
			if (user.isEmpty()) {
			    user = userRepository.findByEmailAndTypeAndIsDeleted(username, TypeConstant.SUBADMIN.value(), false);
			}
			if (user.isEmpty()) {
			    user = userRepository.findByEmailAndTypeAndIsDeleted(username, "guest", false);
			}
			if (user.isEmpty()) {
			    throw new UsernameNotFoundException("Username not found");
			}



		return new org.springframework.security.core.userdetails.User(username, user.get().getPassword(),
		getAuthorities(user.get()));
		}
		else {	
			Optional<User> user = userRepository.findByEmailAndTypeAndIsDeleted(username,TypeConstant.ADMIN.value(), false);

			if (user.isEmpty()) {
				throw new UsernameNotFoundException("username not found");
			}
			return new org.springframework.security.core.userdetails.User(user.get().getEmail(), user.get().getPassword(),
					getAuthorities(user.get()));
		}}

	
		
	

	private Set<GrantedAuthority> getAuthorities(User user) {
		Set<GrantedAuthority> authorities = new HashSet<>();
		authorities.add(new SimpleGrantedAuthority(user.getType()));

		return authorities;
	}

}
