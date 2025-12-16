package com.klu.epbe.exception;

public class MissingKpiException extends Exception {
	
	private static final long serialVersionUID = 1L;

	public MissingKpiException(String msg) {
        super(msg);
    }
}
