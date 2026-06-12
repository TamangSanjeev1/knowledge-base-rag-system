package com.corp.kb.service;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public class TextExtractionService {

    private final Tika tika = new Tika();

    public String extract(MultipartFile file) throws IOException, TikaException {
        try (InputStream is = file.getInputStream()) {
            String text = tika.parseToString(is);
            return text == null ? "" : text.trim();
        }
    }
}
