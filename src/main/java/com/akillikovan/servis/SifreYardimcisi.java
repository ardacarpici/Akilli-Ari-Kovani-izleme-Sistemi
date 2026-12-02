package com.akillikovan.servis;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class SifreYardimcisi {

    private SifreYardimcisi() {
    }

    public static String hashle(String sifre) {
        try {
            MessageDigest ozetleyici = MessageDigest.getInstance("SHA-256");
            byte[] ozet = ozetleyici.digest(sifre.getBytes(StandardCharsets.UTF_8));
            StringBuilder metin = new StringBuilder();
            for (byte b : ozet) {
                metin.append(String.format("%02x", b));
            }
            return metin.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algoritması bu sistemde bulunamadı.", e);
        }
    }
}
