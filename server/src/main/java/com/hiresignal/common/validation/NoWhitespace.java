package com.hiresignal.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom Jakarta Validation annotation that enforces no whitespace-only strings
 * while also accepting null (use {@code @NotNull} separately if null is forbidden).
 *
 * <p>Unlike {@code @NotBlank}, this annotation provides a more descriptive message
 * and is designed for combined use with {@code @Size}.
 */
@Documented
@Constraint(validatedBy = NoWhitespace.Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NoWhitespace {

    String message() default "Must not contain leading or trailing whitespace";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<NoWhitespace, String> {
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null) return true; // Use @NotNull for null checks
            return value.equals(value.strip());
        }
    }
}
