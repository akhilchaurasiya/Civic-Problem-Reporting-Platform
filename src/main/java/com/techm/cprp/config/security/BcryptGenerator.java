package com.techm.cprp.config.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BcryptGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        String plain = "akhil123"; // change to desired password
        String hash = enc.encode(plain);
        System.out.println(hash);
    }
}
