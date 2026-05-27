package com.artcode.booking.app.contact.us;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;



@Repository
public interface ContactUsRepository extends JpaRepository<ContactUs, UUID>,PagingAndSortingRepository<ContactUs, UUID>,JpaSpecificationExecutor<ContactUs>{

	

}
