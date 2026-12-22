package com.rdm.coffeejava.service;

import com.rdm.coffeejava.model.User;

/** Giriş ve kayıt işlemlerinin sonucu. */
public record AuthResult(boolean success, String message, User user) {
    public static AuthResult ok(String message, User user) {
        return new AuthResult(true, message, user);
    }

    public static AuthResult fail(String message) {
        return new AuthResult(false, message, null);
    }
}
