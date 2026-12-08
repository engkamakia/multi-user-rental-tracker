package com.rentaltracker.security;

import com.password4j.Hash;
import com.password4j.Password;

public class PasswordHasher {

    public String hashPassword(String plainPassword) {
        Hash hash = Password.hash(plainPassword).withArgon2();
        return hash.getResult();
    }

    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        return Password.check(plainPassword, hashedPassword).withArgon2();
    }
}