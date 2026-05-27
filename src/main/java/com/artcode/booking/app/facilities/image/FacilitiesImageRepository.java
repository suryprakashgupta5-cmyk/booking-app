package com.artcode.booking.app.facilities.image;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilitiesImageRepository extends JpaRepository<FacilitiesImage, UUID> {

	List<FacilitiesImage> findByFacilitiesId(UUID facilitiesId);

}
