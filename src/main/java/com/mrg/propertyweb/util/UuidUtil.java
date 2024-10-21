package com.mrg.propertyweb.util;

/**
 *
 * @author Suranga
 */
public class UuidUtil {

    public static String getUUID() {

        return java.util.UUID.randomUUID().toString().replace("-", "");

    }

}
