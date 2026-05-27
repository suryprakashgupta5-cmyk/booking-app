package com.artcode.booking.app.smtp.setting;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.artcode.booking.app.utils.JsonUtils;

@Service
public class SmtpSettingServiceImpl implements SmtpSettingService {
	
	
	private final SmtpSettingRepository repository;
	private final JsonUtils utils;
	
	

	public SmtpSettingServiceImpl(SmtpSettingRepository repository, JsonUtils utils) {
		super();
		this.repository = repository;
		this.utils = utils;
	}

	@Override
	public String saveEmailConfiguration(SmtpSettingDto dto) {
		if (dto.getId() != null) {
			SmtpSetting emailConfiguration=repository.findById(dto.getId()).get();
			emailConfiguration.setEmail(dto.getEmail());
			emailConfiguration.setPort(dto.getPort());
			emailConfiguration.setSmtp(dto.getSmtp());
			emailConfiguration.setPassword(dto.getPassword());
			repository.save(emailConfiguration);
		}else {
			
			SmtpSetting emailConfiguration = new SmtpSetting();
			emailConfiguration.setEmail(dto.getEmail());
			emailConfiguration.setPort(dto.getPort());
			emailConfiguration.setSmtp(dto.getSmtp());
			emailConfiguration.setPassword(dto.getPassword());
			repository.save(emailConfiguration);
			
		}
		return utils.objectMapperSuccess("saved successfully");
	}

	@Override
	public String getEmailConfiguration(UUID id) {
		Optional<SmtpSetting> optional = this.repository.findById(id);
			if(optional.isPresent()) {
				SmtpSetting emailConfiguration = optional.get();
				SmtpSettingDto emailConfigurationResponse = new SmtpSettingDto();
				emailConfigurationResponse.setEmail(emailConfiguration.getEmail());
				emailConfigurationResponse.setId(emailConfiguration.getId());
				emailConfigurationResponse.setPort(emailConfiguration.getPort());
				emailConfigurationResponse.setSmtp(emailConfiguration.getSmtp());
				emailConfigurationResponse.setPassword(emailConfiguration.getPassword());
				return utils.objectMapperSuccess(emailConfigurationResponse,"get mail configuration Successfully");
						}
				return utils.objectMapperError("record not found");
	}

	@Override
	public String getAllEmailConfiguration() {
		List<SmtpSetting> emailConfigurationList = this.repository.findAll();
		List<SmtpSettingDto> emailConfigurationResponsList = emailConfigurationList.stream()
				.map(emailConfiguration  -> {
					SmtpSettingDto emailConfigurationResponse = new SmtpSettingDto();
					emailConfigurationResponse.setEmail(emailConfiguration.getEmail());
					emailConfigurationResponse.setId(emailConfiguration.getId());
					emailConfigurationResponse.setPort(emailConfiguration.getPort());
					emailConfigurationResponse.setSmtp(emailConfiguration.getSmtp());
					emailConfigurationResponse.setPassword(emailConfiguration.getPassword());
					return emailConfigurationResponse;
				}).collect(Collectors.toList());
			
			return utils.objectMapperSuccess(emailConfigurationResponsList,"get mail configuration Successfully");
	}

}
