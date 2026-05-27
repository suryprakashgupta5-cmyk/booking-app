package com.artcode.booking.app.constant;

public enum StatusConstant {
	
	ACTIVE("ACTIVE"),
	DE_ACTIVE("DE-ACTIVE"),
	INACTIVE("INACTIVE"),
	PENDING("PENDING"),
	ACCEPT("ACCEPT"),
	REJECT("REJECT"),
	SCHEDULED("SCHEDULED"),
	CANCELLED("CANCELLED"),
	FINISHED("FINISHED"),
	POSTPONED("POSTPONED"),

	
	UPCOMING("UPCOMING"),
	COMPLITED("COMPLITED"),
	
	CANCELED("CANCELED"),
	REMINDER("REMINDER"),
	BOOKED("BOOKED"),
	
	
	BOOKING("BOOKING"),
	
	 DELETED ("DELETED"),
	 NOT_DELETED("NOT-DELETED"),
	 LANE1("Lane 1"),
	 LANE2("Lane 2"),
	 
	 
	 FAILURE("failure"),
	 SUCCESS("success"),
	 CONFIRMED("CONFIRMED"),
	 
	 AVAILABLE("AVAILABLE"),
	 WAITING ("WAITING"),
	 NOT_AVAILABLE("NOT-AVAILABLE"),
	 
	 ACTIVITY("ACTIVITY"),
	 SWIMMING("SWIMMING"),
	
	 OPEN("OPEN"),
	 FREEZE("FREEZE"),
	 
	ALL("ALL"),
	SELECTED_USERS("SELECTED-USERS"),
	
	FULL("FULL"),
	NOT_FULL("NOT-FULL")
	 
	
	
		
;
	private String status;

	private int statusValue;

	private StatusConstant(String status) {
		this.status = status;
	}

	private StatusConstant(int statusValue) {
		this.statusValue = statusValue;
	}

	public String value() {
		return status.toString();
	}


}
