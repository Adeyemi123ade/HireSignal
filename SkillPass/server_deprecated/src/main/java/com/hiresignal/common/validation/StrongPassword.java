package com.hiresignal.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;
import java.util.regex.Pattern;

/**
 * Validates password strength for HireSignal user accounts.
 *
 * <p>Requirements:
 * <ul>
 *   <li>Minimum 8 characters</li>
 *   <li>At least one uppercase letter</li>
 *   <li>At least one lowercase letter</li>
 *   <li>At least one digit</li>
 *   <li>At least one special character ({@code !@#$%^&*})</li>
 * </ul>
 */
@Documented
@Constraint(validatedBy = StrongPassword.Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface StrongPassword {

    String message() default "Password must be at least 8 characters and contain uppercase, lowercase, digit, and special character";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<StrongPassword, String> {

        private static final Pattern UPPERCASE  = Pattern.compile("[A-Z]");
        private static final Pattern LOWERCASE  = Pattern.compile("[a-z]");
        private static final Pattern DIGIT      = Pattern.compile("[0-9]");
        private static final Pattern SPECIAL    = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");
        private static final int     MIN_LENGTH = 8;

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null) return true; // Use @NotNull separately

            context.disableDefaultConstraintViolation();

            if (value.length() < MIN_LENGTH) {
                context.buildConstraintViolationWithTemplate(
                        "Password must be at least " + MIN_LENGTH + " characters long"
                ).addConstraintViolation();
                return false;
            }
            if (!UPPERCASE.matcher(value).find()) {
                context.buildConstraintViolationWithTemplate("Password must contain at least one uppercase letter").addConstraintViolation();
                return false;
            }
            if (!LOWERCASE.matcher(value).find()) {
                context.buildConstraintViolationWithTemplate("Password must contain at least one lowercase letter").addConstraintViolation();
                return false;
            }
            if (!DIGIT.matcher(value).find()) {
                context.buildConstraintViolationWithTemplate("Password must contain at least one digit").addConstraintViolation();
                return false;
            }
            if (!SPECIAL.matcher(value).find()) {
                context.buildConstraintViolationWithTemplate("Password must contain at least one special character").addConstraintViolation();
                return false;
            }
            return true;
        }
    }
}
