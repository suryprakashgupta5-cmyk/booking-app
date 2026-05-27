package com.artcode.booking.app.facilities;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;



public interface FacilitiesRepository extends JpaRepository<Facilities, UUID>,PagingAndSortingRepository<Facilities, UUID>,JpaSpecificationExecutor<Facilities>{

	Page<Facilities> findAllByOrderByCreatedAtDesc(Pageable pageable);

	List<Facilities> findAllByOrderByCreatedAtDesc();

	Page<Facilities> findAllByOrderByUpdatedAtDesc(Pageable pageable);

	List<Facilities> findAllByOrderByUpdatedAtDesc();

	
}
