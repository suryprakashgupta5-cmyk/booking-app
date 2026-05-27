package com.artcode.booking.app.user.otp;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserOtpRepository extends JpaRepository<UserOtp, UUID> {

	UserOtp findByEmail(String email);

}
