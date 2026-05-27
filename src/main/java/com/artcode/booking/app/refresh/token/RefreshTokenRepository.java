package com.artcode.booking.app.refresh.token;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository  extends JpaRepository<RefreshToken, UUID>{

	Optional<RefreshToken> findByToken(String token);

	List<RefreshToken> findByUserId(UUID id);

}
