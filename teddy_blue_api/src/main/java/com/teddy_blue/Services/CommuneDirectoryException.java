package com.teddy_blue.Services;

/** L'annuaire des communes ne repond pas. */
public class CommuneDirectoryException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CommuneDirectoryException(Throwable cause) {
	super(cause);
    }
}
