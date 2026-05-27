package com.artcode.booking.app.constant;

public enum TypeConstant {
	
	USER("USER"),
	ADMIN("ADMIN"),
	SUBADMIN("SUB-ADMIN"),
	BUSINESS("BUSINESS"),
	CLIENT("CLIENT"),
	TODAYS("TODAYS"),
	WEEKLY("WEEKLY"),
	GAME("GAME"),
	EVENT("EVENT"),
	OPEN("OPEN"),
	CLOSE("CLOSE"),
	CUSTOM_DATE("CUSTOM-DATE"),
	TODAY("TODAY"),
	TOMORROW("TOMORROW"),
	THIS_WEEK("THIS-WEEK"),
	THIS_MONTH("THIS-MONTH"),
	ANYTIME("ANYTIME"),
	MORNING("MORNING"),
	MIDDAY("MIDDAY"),
	AFTERNOON("AFTERNOON"),
	EVENING("EVENING"),
	SUN("SUN"),
	MON("MON"),
	TUE("TUE"),
	WED("WED"),
	THU("THU"),
	FRI("FRI"),
	SAT("SAT"),
	
	
	
	
	
	;

	private String status;

	private int statusValue;

	TypeConstant(String status) {
		// TODO Auto-generated constructor stub
		this.status = status;
	}

	private TypeConstant(int statusValue) {
		this.statusValue = statusValue;
	}

	public String value() {
		return status.toString();
	}

}
