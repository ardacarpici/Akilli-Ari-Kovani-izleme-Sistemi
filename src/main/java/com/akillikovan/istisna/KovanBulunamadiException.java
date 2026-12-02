package com.akillikovan.istisna;

public class KovanBulunamadiException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int kovanId;

    public KovanBulunamadiException(int kovanId) {
        super(kovanId + " numaralı kovan bulunamadı. Silinmiş olabilir, listeyi yenileyin.");
        this.kovanId = kovanId;
    }

    public int getKovanId() {
        return kovanId;
    }
}
