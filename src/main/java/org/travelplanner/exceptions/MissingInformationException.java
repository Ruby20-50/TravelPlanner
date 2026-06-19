package com.travelplanner.exceptions;

/**
 * Exception class for missing or invalid travel information.
 * Thrown when the user does not provide important details such as
 * means of transport, accommodation, or travel destinations.
 *
 * @author Ruba
 */
public class MissingInformationException extends Exception {

    /**
     * Creates a new MissingInformationException with the given error message.
     *
     * @param message Description of the error
     */
    public MissingInformationException(String message) {
        super(message);
    }

    /**
     * Returns the error message.
     *
     * @return Error message
     */
    @Override
    public String getMessage() {
        return super.getMessage();
    }
}