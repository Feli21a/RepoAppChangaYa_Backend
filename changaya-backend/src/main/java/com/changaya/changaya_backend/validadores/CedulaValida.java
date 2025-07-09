package com.changaya.changaya_backend.validadores;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = CedulaValidador.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface CedulaValida {
    String message() default "Cédula uruguaya inválida";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

