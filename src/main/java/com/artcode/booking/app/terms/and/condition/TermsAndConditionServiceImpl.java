package com.artcode.booking.app.terms.and.condition;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.artcode.booking.app.contact.us.ContactUsRepository;
import com.artcode.booking.app.privacy.policy.PrivacyPolicyRepository;
import com.artcode.booking.app.utils.JsonUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TermsAndConditionServiceImpl implements  TermsAndConditionService{
	
	
	private final TermsAndConditionRepository repository;
	private final PrivacyPolicyRepository policyRepository;
	private final ContactUsRepository contactUsRepository;

	
	private final JsonUtils utils;
	
	

	

	@Override
	public String save(TermsAndConditionDto request) {
		// TODO Auto-generated method stub
		TermsAndCondition termsAndCondition = null;
		if(request.getId() != null) {
			termsAndCondition = this.repository.findById(request.getId()).orElse(new TermsAndCondition());
			
		}else {
			termsAndCondition = new TermsAndCondition();
		}
		termsAndCondition.setTermsAndCondition(request.getTermsAndCondition());
		this.repository.save(termsAndCondition);
		return utils.objectMapperSuccess("terms and condition save successfully");
	}
	
//	@Override
//	public String save1(UUID id, String termsAndCondition) {
//		TermsAndCondition termsAndCondition1 = null;
//		if(id != null ) {
//			termsAndCondition1 = this.repository.findById(id).orElse(new TermsAndCondition());
//			
//		}else {
//			termsAndCondition1 = new TermsAndCondition();
//		}
//		termsAndCondition1.setTermsAndCondition(termsAndCondition);
//		this.repository.save(termsAndCondition1);
//		return utils.objectMapperSuccess("terms and condition save successfully");
//	}
 
	@Override
	public String findById(UUID id) {
		// TODO Auto-generated method stub
		Optional<TermsAndCondition> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			TermsAndCondition termsAndCondition = optional.get();
			TermsAndConditionDto response = new TermsAndConditionDto();
			response.setId(termsAndCondition.getId());
			response.setTermsAndCondition( termsAndCondition.getTermsAndCondition());
			return utils.objectMapperSuccess(response,"terms and condition get successfully");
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
		List<TermsAndCondition> conditions = this.repository.findAll();
		List<TermsAndConditionDto> conditionDtos = conditions.stream().map(termsAndCondition->{
			TermsAndConditionDto response = new TermsAndConditionDto();
			response.setId(termsAndCondition.getId());
			response.setTermsAndCondition(termsAndCondition.getTermsAndCondition());
			return response;
		}).collect(Collectors.toList());
		
		return utils.objectMapperSuccess(conditionDtos,"terms and condition get successfully");
	}

	@Override
	public String deletePreviouData() {
		// TODO Auto-generated method stub
		repository.deleteAll();
		policyRepository.deleteAll();
		contactUsRepository.deleteAll();
		return utils.objectMapperSuccess("deleteAllData");
	}

	

}
