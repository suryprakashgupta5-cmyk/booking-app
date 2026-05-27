package com.artcode.booking.app.contact.us;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.artcode.booking.app.utils.JsonUtils;

import lombok.RequiredArgsConstructor;





@Service
@RequiredArgsConstructor
public class ContactUsServiceImpl implements ContactUsService{
	
	
	private  final ContactUsRepository contactUsRepository;
	private final JsonUtils utils;
	private final ContactUsMapper mapper;

	
	

	
	@Override
	public String save(ContactUsDto request) {
		// TODO Auto-generated method stub
		ContactUs contactUs =null;
		if(request.getId() != null) {
			Optional<ContactUs> optional = this.contactUsRepository.findById(request.getId());
			if (optional.isPresent()) {
				contactUs = optional.get();
			}
		}if(contactUs == null) {
			contactUs = new ContactUs();
		}
		contactUs.setContactUs(request.getContactUs());
		
		this.contactUsRepository.save(contactUs);
		return utils.objectMapperSuccess(request.getId() != null ? "Updated successfully" : "Saved successfully");
		
		}
	
	
//	@Override
//	public String save1(UUID id, String contactUs) {
//		ContactUs contactUs1 =null;
//		if(id != null) {
//			Optional<ContactUs> optional = this.contactUsRepository.findById(id);
//			if (optional.isPresent()) {
//				contactUs1 = optional.get();
//			}
//		}if(contactUs1 == null) {
//			contactUs1 = new ContactUs();
//		}
//		contactUs1.setContactUs(contactUs);
//		
//		this.contactUsRepository.save(contactUs1);
//		return utils.objectMapperSuccess(id!= null ? "Updated successfully" : "Saved successfully");
//		
//	}
	

	@Override
	public String findById(UUID id) {
		// TODO Auto-generated method stub
		Optional<ContactUs> optional = this.contactUsRepository.findById(id);
		if(optional.isPresent()) {
			ContactUs contactUs = optional.get();
			ContactUsDto dto = new ContactUsDto();
			dto.setId(contactUs.getId());
			dto.setContactUs(contactUs.getContactUs());
			
			return utils.objectMapperSuccess(dto,"get contact us info by id");
		}
		return utils.objectMapperError("Record not found");
	}

	@Override
	public String delete(UUID id) {
		this.contactUsRepository.deleteById(id);
		return utils.objectMapperError("Record deleted successfully");
		
	}

	@Override
	public String getAll() {
		// TODO Auto-generated method stub
	
		List<ContactUs> contactUsList = this.contactUsRepository.findAll();
		List<ContactUsDto> dtos = new ArrayList<>();
		for(ContactUs us : contactUsList) {
			ContactUsDto dto = new ContactUsDto();
			dto.setId(us.getId());
			dto.setContactUs(us.getContactUs());
			dtos.add(dto);
		}
		
		return utils.objectMapperSuccess(dtos, "get all contact us list");
	}


	
	
	

}
