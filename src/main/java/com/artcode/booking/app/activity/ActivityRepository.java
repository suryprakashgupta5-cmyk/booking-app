package com.artcode.booking.app.activity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, UUID> {

	Optional<Activity> findByActivityAndIsDeleted(String activity, boolean b);

	//List<Activity> findByIsDeleted(boolean b);

	List<Activity> findByIsDeletedOrderByCreatedAtDesc(boolean b);

}
