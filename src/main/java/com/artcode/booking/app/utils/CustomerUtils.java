package com.artcode.booking.app.utils;

import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.CustomerSearchResult;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.CustomerSearchParams;

public class CustomerUtils {
	
	
		public static Customer findCustomerByEmail(String email) throws StripeException {
		CustomerSearchParams params =
		CustomerSearchParams
		.builder()
		.setQuery("email:'" + email + "'")
		.build();
		CustomerSearchResult result = Customer.search(params);
		return result.getData().size() > 0 ? result.getData().get(0) : null;
		}
		
		
		
		
		public static Customer createCustomer(String email, String name) throws StripeException {
		Customer customer;
		CustomerCreateParams customerCreateParams = CustomerCreateParams.builder()
		.setName(name)
		.setEmail(email)
		.build();
		customer = Customer.create(customerCreateParams);
		return customer;
		}
		

}
