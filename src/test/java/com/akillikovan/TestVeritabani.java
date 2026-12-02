package com.akillikovan;

import com.akillikovan.veritabani.Veritabani;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestVeritabani {

    private final Path dosya;
    private final Veritabani veritabani;

    public TestVeritabani() throws IOException {
        dosya = Files.createTempFile("kovan-test-", ".db");
        veritabani = new Veritabani(dosya.toString());
        veritabani.tablolariOlustur();
    }

    public Veritabani getVeritabani() {
        return veritabani;
    }

    public void sil() throws IOException {
        Files.deleteIfExists(dosya);
    }
}
