package com.artcode.booking.app.privacy.policy;

import java.util.UUID;

public interface PrivacyPolicyService {
	
	String save (PrivacyPolicyDto request);
	
	//String save1 ( UUID id,String privacyPolicy);
	 
	 String findById (UUID id);
	 
	 String delete (UUID id);
	 
	 String getAll ();

}
