package com.artcode.booking.app.terms.and.condition;

import java.util.UUID;



public interface TermsAndConditionService {
	
	String save (TermsAndConditionDto request);
	
	//String save1 (UUID id,String termsAndCondition);
	

	 
	 String findById (UUID id);
	 
	 String delete (UUID id);
	 
	 String getAll ();
	 
	 String deletePreviouData();
	 

}
