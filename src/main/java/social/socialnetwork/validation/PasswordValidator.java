package social.socialnetwork.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.ArrayList;
import java.util.List;

import social.socialnetwork.constants.RegexConstants;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isBlank()) {
            return true;
        }

        List<String> errors = new ArrayList<>();
        if (password.length() < 8) {
            errors.add("Password must be at least 8 characters long");
        }
        if (!password.matches(RegexConstants.PASSWORD_UPPERCASE_REGEX)) {
            errors.add("Password must contain at least one uppercase letter");
        }
        if (!password.matches(RegexConstants.PASSWORD_LOWERCASE_REGEX)) {
            errors.add("Password must contain at least one lowercase letter");
        }
        if (!password.matches(RegexConstants.PASSWORD_DIGIT_REGEX)) {
            errors.add("Password must contain at least one digit");
        }
        if (!password.matches(RegexConstants.PASSWORD_SPECIAL_CHAR_REGEX)) {
            errors.add("Password must contain at least one special character");
        }
        if (password.matches(RegexConstants.PASSWORD_WHITESPACE_REGEX)) {
            errors.add("Password must not contain spaces");
        }

        if (errors.isEmpty()) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        for (String error : errors) {
            context.buildConstraintViolationWithTemplate(error)
                    .addConstraintViolation();
        }
        return false;
    }
}
