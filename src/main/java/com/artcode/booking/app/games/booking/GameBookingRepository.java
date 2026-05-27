package com.artcode.booking.app.games.booking;

import java.time.LocalDate;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Repository;

import com.artcode.booking.app.user.User;



@Repository
public interface GameBookingRepository  extends JpaRepository<GameBooking, UUID>,PagingAndSortingRepository<GameBooking, UUID>,JpaSpecificationExecutor<GameBooking>{

	List<GameBooking> findByOccuranceId(UUID occuranceId);


	Optional<GameBooking> findByUserIdAndOccuranceId(UUID userId, UUID occuranceId);


	Page<GameBooking> findByUserIdAndDateAfterOrderByCreatedAtAsc(Pageable pageable, UUID userId, LocalDate after);
	
	Page<GameBooking> findByUserIdAndDateBeforeOrderByCreatedAtAsc(Pageable pageable, UUID userId, LocalDate befrore);


	List<GameBooking> findByOccuranceIdAndStatusIn(UUID id, List<String> status);


	


	List<GameBooking> findByDateAndTypeAndTimeAndLane(LocalDate date, String type, LocalTime time, String lane);


	List<GameBooking> findByDateAndTypeAndTime(LocalDate date, String type, LocalTime time);


	Optional<User> findByDateAndTypeAndTimeAndUserId(LocalDate date, String type, LocalTime time, UUID userId);


	Optional<GameBooking> findByEmailAndOccuranceId(String email, UUID gamesId);


	boolean existsByOccuranceIdIn(List<UUID> occuranceIds);


	Page<GameBooking> findByUserIdAndTypeAndDateAfterOrderByCreatedAtAsc(Pageable pageable, UUID userId, String type,
			LocalDate upcoming);


	Page<GameBooking> findByUserIdAndTypeAndDateBeforeOrderByCreatedAtAsc(Pageable pageable, UUID userId, String type,
			LocalDate today);


	GameBooking findByOccuranceIdAndStatusOrderByCreatedAtAsc(UUID occuranceId, String value);


	List<GameBooking> findByOccuranceIdAndStatus(UUID occuranceId, String value);


	List<GameBooking> findByUserIdAndDateBeforeOrderByCreatedAtAsc(UUID userId, LocalDate today);


	List<GameBooking> findByUserIdAndDateAfterOrderByCreatedAtAsc(UUID userId, LocalDate upcoming);


	//Optional<GameBooking> findByUserIdAndOccuranceIdOrderByCreatedAtDesc(UUID userId, UUID occuranceId);
	


GameBooking findFirstByUserIdAndOccuranceIdOrderByCreatedAtDesc(UUID userId, UUID occuranceId);


List<GameBooking> findByDateAndType(LocalDate today, String value);


List<GameBooking> findByDateAndTypeAndTimeAndLaneAndStatus(LocalDate date, String type, LocalTime time, String lane,
		String status);


List<GameBooking> findByDateAndTypeAndStatus(LocalDate today, String type, String status);


List<GameBooking> findByTime(LocalTime timeSlot);


List<GameBooking> findByOccuranceIdIn(List<UUID> occurancesIds);


	
Page<GameBooking> findByUserIdOrderByCreatedAtAsc(Pageable pageable,UUID userId);

List<GameBooking> findByUserIdOrderByCreatedAtAsc(UUID userId);


GameBooking findFirstByOccuranceIdAndStatusOrderByCreatedAtAsc(UUID id, String value);


	


	

	



	

}
