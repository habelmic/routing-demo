package com.mhabel.exception;

public class InvalidCountryException extends RuntimeException {

	public InvalidCountryException(String countryCode) {
		super("Unknown country code: " + countryCode);
	}
}
