package com.akillikovan.istisna;

public class VeriTabaniException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public VeriTabaniException(String mesaj, Throwable neden) {
        super(mesaj, neden);
    }
}
