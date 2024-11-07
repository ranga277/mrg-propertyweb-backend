package com.mrg.propertyweb.exceptions;

/**
 *
 * @author yohan
 */
public class NotImplementedException extends CustomException {

    public NotImplementedException() {
        super(NOT_IMPLEMENTED, "Not Implemented.", "NotImplemented", "Not Implemented.");
    }

    public NotImplementedException(String message) {
        super(NOT_IMPLEMENTED, message, "NotImplemented", "Not Implemented.");
    }

}
