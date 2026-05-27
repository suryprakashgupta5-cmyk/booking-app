package com.artcode.booking.app.refresh.token;

import java.sql.Types;
import java.time.Instant;

import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;

import com.artcode.booking.app.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "refresh_token")
public class RefreshToken {
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@JdbcTypeCode(Types.VARCHAR)
	@Column(length = 36)
	private UUID id;

	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;
	
	@Column(nullable = false, unique = true)
	private String token;
	
	@Column(name = "expiry_Date")
	private Instant expiryDate;

	public RefreshToken(UUID id) {
		super();
		this.id = id;
	}

	

}
