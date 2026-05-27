package com.artcode.booking.app.contact.us.customer;

import org.springframework.stereotype.Service;

import com.artcode.booking.app.user.User;
import com.artcode.booking.app.utils.JsonUtils;

@Service
public class ContactUsCustomerServiceImpl implements ContactUsCustomerService{
	
	
	private final ContactUsCustomerRepository repository;
	private final JsonUtils utils;
	
	public ContactUsCustomerServiceImpl(ContactUsCustomerRepository repository, JsonUtils utils) {
		super();
		this.repository = repository;
		this.utils = utils;
	}

	@Override
	public String saveContactUs(ContactUsCustomerDto request) {
		
		
		// TODO Auto-generated method stub
		
		ContactUsCustomer contactUsCustomer = new ContactUsCustomer();
		contactUsCustomer.setDescription(request.getDescription());
		contactUsCustomer.setEmail(request.getEmail());
		contactUsCustomer.setMobileNumber(request.getMobileNumber());
		contactUsCustomer.setName(request.getName());
		contactUsCustomer.setUser(new User(request.getUserId()));
		this.repository.save(contactUsCustomer);
		
		
		return utils.objectMapperSuccess("contact us saved successfully");
	}

	@Override
	public String getAll() {
		// TODO Auto-generated method stub
		
		
		return null;
	}

}
