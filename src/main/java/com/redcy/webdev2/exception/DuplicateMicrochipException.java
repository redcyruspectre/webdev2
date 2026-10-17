package com.redcy.webdev2.exception;

public class DuplicateMicrochipException extends RuntimeException {

    public DuplicateMicrochipException(String microchipNumber) {
        super("A pet with microchip number '" + microchipNumber + "' already exists.");
    }
}
