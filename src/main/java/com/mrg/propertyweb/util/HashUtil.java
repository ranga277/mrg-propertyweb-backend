/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

/**
 *
 * @author Yohan
 */
public class HashUtil {

    static String salt = "[B@6267c3bb";

    public static String getSecurePassword(String passwordToHash) throws Exception {
        String generatedPassword = null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            md.update(salt.getBytes());
            byte[] bytes = md.digest(passwordToHash.getBytes());

            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < bytes.length; i++) {
                sb.append(Integer.toString((bytes[i] & 0xff) + 0x100, 16)
                        .substring(1));
            }

            generatedPassword = sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new Exception("Password generation error");
        }
        return generatedPassword;
    }

    public static boolean verifyPassword(String passwordHash, String password) throws Exception {
        boolean matched = false;
        try {
            String hash = getSecurePassword(password);
            if (passwordHash.equals(hash)) {
                matched = true;
            }
        } catch (Exception ex) {
            throw new Exception("Password matching error.");
        }
        return matched;
    }

    private static String getSalt() throws NoSuchAlgorithmException, NoSuchProviderException {
        SecureRandom sr = SecureRandom.getInstance("SHA1PRNG", "SUN");

        byte[] salt = new byte[16];
        sr.nextBytes(salt);
        return salt.toString();
    }
}
