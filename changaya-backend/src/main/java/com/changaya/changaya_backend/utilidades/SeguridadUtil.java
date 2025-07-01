package com.changaya.changaya_backend.utilidades;

import org.springframework.security.crypto.bcrypt.BCrypt;

public class SeguridadUtil {
    public static String hashPassword(String contrasena) {
        return BCrypt.hashpw(contrasena, BCrypt.gensalt());
    }

    public static boolean verificarContrasena(String raw, String hashed) {
        return BCrypt.checkpw(raw, hashed);
    }
}

