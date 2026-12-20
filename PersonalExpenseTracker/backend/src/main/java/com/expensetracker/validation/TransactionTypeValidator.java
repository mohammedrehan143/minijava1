package com.expensetracker.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Bean Validation annotation ensuring transaction/category type is INCOME or EXPENSE.
 */
@Documented
@Constraint(validatedBy = TransactionTypeValidator.Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface TransactionTypeValidator {
    String message() default "Type must be INCOME or EXPENSE";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<TransactionTypeValidator, String> {
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null) {
                return false;
            }
            return "INCOME".equalsIgnoreCase(value) || "EXPENSE".equalsIgnoreCase(value);
        }
    }
}
