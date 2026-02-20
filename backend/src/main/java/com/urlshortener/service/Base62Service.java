package com.urlshortener.service;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
@Service
public class Base62Service {
    private static final String CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;
    private final SecureRandom random = new SecureRandom();

    public String generateCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    public String encode(long number) {
        if (number == 0) return String.valueOf(CHARS.charAt(0));
        StringBuilder sb = new StringBuilder();
        while (number > 0) {
            sb.append(CHARS.charAt((int)(number % 62)));
            number /= 62;
        }
        return sb.reverse().toString();
    }
}
