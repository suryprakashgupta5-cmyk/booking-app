package com.artcode.booking.app.privacy.policy;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.artcode.booking.app.utils.JsonUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PrivacyPolicyServiceImpl implements  PrivacyPolicyService{
	
	
	private final PrivacyPolicyRepository repository;
	private final JsonUtils utils;

	

	
	@Override
	public String save(PrivacyPolicyDto request) {
		// TODO Auto-generated method stub
		PrivacyPolicy privacyPolicy = null;
		if(request.getId() != null) {
			privacyPolicy = this.repository.findById(request.getId()).orElse(new PrivacyPolicy());
			
		}else {
			privacyPolicy = new PrivacyPolicy();
		}
		privacyPolicy.setPrivacyPolicy(request.getPrivacyPolicy() );
		this.repository.save(privacyPolicy);
		return utils.objectMapperSuccess("privacy policy save successfully");
		
	}
	
//	@Override
//	public String save1(UUID id, String privacyPolicy) {
//		PrivacyPolicy privacyPolicy1 = null;
//		if(id != null) {
//			privacyPolicy1 = this.repository.findById(id).orElse(new PrivacyPolicy());
//			
//		}else {
//			privacyPolicy1 = new PrivacyPolicy();
//		}
//		privacyPolicy1.setPrivacyPolicy(privacyPolicy);
//		this.repository.save(privacyPolicy1);
//		return utils.objectMapperSuccess("privacy policy save successfully");
//	}

	@Override
	public String findById(UUID id) {
		// TODO Auto-generated method stub
		Optional<PrivacyPolicy> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			PrivacyPolicy termsAndCondition = optional.get();
			PrivacyPolicyDto response = new PrivacyPolicyDto();
			response.setId(termsAndCondition.getId());
			response.setPrivacyPolicy(termsAndCondition.getPrivacyPolicy() );
			return utils.objectMapperSuccess(response,"privacy policy get successfully");
		}
		return utils.objectMapperError("record not found");
	}

	@Override
	public String delete(UUID id) {
		this.repository.deleteById(id);
		return utils.objectMapperError("Record deleted successfully");
	}

	@Override
	public String getAll() {
		// TODO Auto-generated method stub
				List<PrivacyPolicy> conditions = this.repository.findAll();
				List<PrivacyPolicyDto> conditionDtos = conditions.stream().map(termsAndCondition->{
					PrivacyPolicyDto response = new PrivacyPolicyDto();
					response.setId(termsAndCondition.getId());
					response.setPrivacyPolicy(termsAndCondition.getPrivacyPolicy() );
					return response;
				}).collect(Collectors.toList());
				
				return utils.objectMapperSuccess(conditionDtos,"privacy policy get successfully");
	}


	

}
