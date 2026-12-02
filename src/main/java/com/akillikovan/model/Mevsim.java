package com.akillikovan.model;

public enum Mevsim {
    ILKBAHAR("İlkbahar"),
    YAZ("Yaz"),
    SONBAHAR("Sonbahar"),
    KIS("Kış");

    private final String etiket;

    Mevsim(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }

    public static Mevsim aydan(int ay) {
        return switch (ay) {
            case 3, 4, 5 -> ILKBAHAR;
            case 6, 7, 8 -> YAZ;
            case 9, 10, 11 -> SONBAHAR;
            case 12, 1, 2 -> KIS;
            default -> throw new IllegalArgumentException("Geçersiz ay: " + ay);
        };
    }

    @Override
    public String toString() {
        return etiket;
    }
}
