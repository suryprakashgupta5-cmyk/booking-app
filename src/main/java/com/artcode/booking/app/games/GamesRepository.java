package com.artcode.booking.app.games;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;




public interface GamesRepository extends JpaRepository<Games, UUID>,PagingAndSortingRepository<Games, UUID>,JpaSpecificationExecutor<Games>{

	List<Games> findByIsDeleted(boolean b);

	Optional<Games> findByStartDateAndEndDateAndActivityIdAndIsDeleted(LocalDate startDate, LocalDate endDate,UUID activityId,boolean b);

	Optional<Games>findByStartDateAndEndDateAndActivityIdAndIsDeletedAndStartTimeAndEndTime(LocalDate startDate,
			LocalDate endDate, UUID activityId, boolean b, LocalTime startTime, LocalTime endTime);

}
