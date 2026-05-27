package com.artcode.booking.app.occurance;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;



@Repository
public interface OccuranceRepository  extends JpaRepository<Occurance, UUID>,PagingAndSortingRepository<Occurance, UUID>,JpaSpecificationExecutor<Occurance>{

	void deleteByGamesId(UUID gamesId);

	List<Occurance> findBygamesId(UUID id);
	
	//List<Occurance> findByDate(LocalDate date);

//	List<Occurance>  findByDateOrderByCreatedAtAsc(LocalDate date);

	List<Occurance> findByDate(LocalDate date);

	List<Occurance> findBygamesIdOrderByDateAsc(UUID gameId);

	//List<Occurance>findByDateAndStatusOrderByCreatedAtAsc(LocalDate date,String status);

	void deleteAllByGamesId(UUID id);

	//List<Occurance> findByDateAndStatus(LocalDate date, String value);

	List<Occurance>  findByDateAndStatusAndIsDeletedOrderByCreatedAtAsc(LocalDate date, String value,boolean b);

	List<Occurance>  findByDateAndIsDeletedAndStatus(LocalDate date, boolean b, String value);

	

}
