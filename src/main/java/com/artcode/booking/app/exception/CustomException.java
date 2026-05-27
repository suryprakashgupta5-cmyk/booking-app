package com.artcode.booking.app.exception;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class CustomException extends RuntimeException {

	public String getErrorCode() { 
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private HttpStatus httpStatus;
	
	private String errorCode;
	
	private String message;
	
	public CustomException() {
		
	}
	
	public CustomException(String message) {
		super();
		this.message = message;
	}

	public CustomException( String message,HttpStatus httpStatus) {
		super();
		this.httpStatus = httpStatus;
		this.message = message;
	}
	
	public CustomException(String errorCode, String message) {
		super();
		this.errorCode = errorCode;
		this.message = message;
	}
	
	public HttpStatus getHttpStatus() {
		return httpStatus;
	}

	public void setHttpStatus(HttpStatus httpStatus) {
		this.httpStatus = httpStatus;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	
	
	

}
