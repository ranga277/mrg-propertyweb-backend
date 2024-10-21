package com.mrg.propertyweb.exceptions;

/**
 *
 * @author suranga
 */
public class AccountDoesNotFoundException extends CustomException{
    
    public AccountDoesNotFoundException() {
        super(USER_DOES_NOT_EXIST, "Account cannot be retrieved.", "AccountDoesNotFound", "Account does not found");
    }
    
    public AccountDoesNotFoundException(String messease) {
        super(USER_DOES_NOT_EXIST, messease, "AccountDoesNotFound", "Account does not found");
    }
}
