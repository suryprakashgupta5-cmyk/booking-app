package com.artcode.booking.app.contact.us.customer;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import com.artcode.booking.app.banner.Banner;

@Repository
public interface ContactUsCustomerRepository  extends JpaRepository<ContactUsCustomer, UUID>,PagingAndSortingRepository<ContactUsCustomer, UUID>,JpaSpecificationExecutor<Banner>{

}
