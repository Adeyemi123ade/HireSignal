package com.hiresignal.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;
import java.util.regex.Pattern;

/**
 * Validates that a string contains only letters, spaces, hyphens, and apostrophes.
 *
 * <p>Designed for human name fields (first name, last name, company name)
 * to prevent injection of special characters or scripts.
 */
@Documented
@Constraint(validatedBy = ValidName.Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidName {

    String message() default "Name may only contain letters, spaces, hyphens, and apostrophes";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ValidName, String> {

        // Allows Unicode letters, spaces, hyphens, apostrophes (for names like O'Brien, Mary-Jane)
        private static final Pattern NAME_PATTERN =
                Pattern.compile("^[\\p{L}\\p{M}' \\-]+$");

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null || value.isBlank()) return true;
            return NAME_PATTERN.matcher(value.trim()).matches();
        }
    }
}
