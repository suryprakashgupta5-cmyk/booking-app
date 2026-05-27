package com.artcode.booking.app.logo.image;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

public interface LogoService {
	
	 String save(MultipartFile logo) throws IOException ;

}
