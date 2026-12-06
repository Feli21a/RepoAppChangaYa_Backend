package com.changaya.changaya_backend.validadores;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CedulaValidador implements ConstraintValidator<CedulaValida, String> {

    @Override
    public boolean isValid(String cedula, ConstraintValidatorContext context) {
        return validarCedulaUruguaya(cedula);
    }

    
    public static boolean validarCedulaUruguaya(String cedula) {
        if (cedula == null) return false;
        cedula = cedula.replaceAll("[^0-9]", "");
        if (cedula.length() < 7 || cedula.length() > 8) return false;
        if (cedula.matches("0+")) return false; // "0000000" da 0 y pasaría

        int[] mult = {2, 9, 8, 7, 6, 3, 4};
        int total = 0;
        int checkDigit = Character.getNumericValue(cedula.charAt(cedula.length() - 1));
        int diff = 8 - cedula.length();
        for (int i = 0; i < cedula.length() - 1; i++)
            total += Character.getNumericValue(cedula.charAt(i)) * mult[i + diff];
        int expected = (10 - (total % 10)) % 10;
        return checkDigit == expected;
    }
}


