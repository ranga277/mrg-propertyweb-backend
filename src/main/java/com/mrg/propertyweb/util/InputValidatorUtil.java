/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.util;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import org.apache.commons.validator.routines.EmailValidator;

/**
 *
 * @author suranga
 */
public class InputValidatorUtil {

    public static boolean isValidEmail(String email) {
        // create the EmailValidator instance
        EmailValidator validator = EmailValidator.getInstance();
        // check for valid email addresses using isValid method
        return validator.isValid(email);
    }

    public static String validateStringProperty(String propertyName, String propertyValue) throws InvalidInputException {

        if (propertyValue == null) {
            throw new InvalidInputException("Invalid " + propertyName);
        }
        propertyValue = propertyValue.trim();
        if (propertyValue.isEmpty()) {
            throw new InvalidInputException("Invalid " + propertyName);
        }
        return propertyValue;
    }

    public static String fillDefaultPropertyValues(String propertyValue) throws CustomException {
        if (propertyValue == null) {
            propertyValue = "";
        } else {
            propertyValue = propertyValue.trim();
        }
        return propertyValue;
    }

}
