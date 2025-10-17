package com.changaya.changaya_backend.validadores;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = CedulaValidador.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface CedulaValida {

    String message() default "Cédula uruguaya inválida";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
