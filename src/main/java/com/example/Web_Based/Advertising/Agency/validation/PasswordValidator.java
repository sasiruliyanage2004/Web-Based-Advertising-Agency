package com.example.Web_Based.Advertising.Agency.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    @Override
    public void initialize(ValidPassword constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isEmpty()) {
            return false;
        }

        // Check for at least one uppercase letter
        boolean hasUppercase = password.chars().anyMatch(Character::isUpperCase);

        // Check for at least one lowercase letter
        boolean hasLowercase = password.chars().anyMatch(Character::isLowerCase);

        // Check for at least one special character
        boolean hasSpecialChar = password.chars().anyMatch(ch ->
                !Character.isLetterOrDigit(ch) && !Character.isWhitespace(ch)
        );

        return hasUppercase && hasLowercase && hasSpecialChar;
    }
}
