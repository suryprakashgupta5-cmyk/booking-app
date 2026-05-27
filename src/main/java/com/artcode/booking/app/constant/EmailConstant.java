package com.artcode.booking.app.constant;

public enum EmailConstant {
	Location("{{Location}}"),
	Date("{{Date}}"),
	Amount("{{Amount}}");
	
	
	private String status;

	private EmailConstant(String status) {
		this.status = status;
	}

	public String getStatus() {
		return status;
	}


	public String value() {
		return this.status;
	}

}
