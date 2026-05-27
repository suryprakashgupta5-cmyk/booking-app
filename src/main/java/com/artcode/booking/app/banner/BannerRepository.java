package com.artcode.booking.app.banner;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface BannerRepository extends JpaRepository<Banner, UUID>,PagingAndSortingRepository<Banner, UUID>,JpaSpecificationExecutor<Banner>{

	List<Banner> findByIsDeletedOrderByCreatedAtDesc(boolean b);

}
