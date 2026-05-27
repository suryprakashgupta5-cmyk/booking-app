package com.artcode.booking.app.logo.image;

import java.io.IOException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.utils.JsonUtils;
import com.artcode.booking.app.utils.UploadFile;

@Service
public class LogoServiceImpl implements LogoService{
	
	private final	LogoRepository repository;
	
	private JsonUtils utils;
	
	private final UploadFile file;
	

	public LogoServiceImpl(LogoRepository repository,JsonUtils utils,UploadFile file) {
		super();
		this.repository = repository;
		this.utils = utils;
		this.file = file;
	}




	@Override
	public String save(MultipartFile logo) throws IOException {
		// TODO Auto-generated method stub
		Logo logo2 = new Logo();
		logo2.setLogo(file.uploadFile(logo, "logo"));
		this.repository.save(logo2);
		return utils.objectMapperSuccess("logo saved successfully");
	}
	
	

}
