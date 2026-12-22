package social.socialnetwork.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.ArrayList;
import java.util.List;

import social.socialnetwork.constants.Constants;
import social.socialnetwork.constants.RegexConstants;
import social.socialnetwork.constants.StringConstants;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        // Let @NotBlank handle null/empty checks
        if (password == null || password.isBlank()) {
            return true;
        }

        List<String> errors = new ArrayList<>();

        if (password.length() < Constants.PASSWORD_MIN_LENGTH) {
            errors.add(StringConstants.PASSWORD_SIZE);
        }
        if (!password.matches(RegexConstants.PASSWORD_UPPERCASE_REGEX)) {
            errors.add(StringConstants.PASSWORD_UPPERCASE);
        }
        if (!password.matches(RegexConstants.PASSWORD_LOWERCASE_REGEX)) {
            errors.add(StringConstants.PASSWORD_LOWERCASE);
        }
        if (!password.matches(RegexConstants.PASSWORD_DIGIT_REGEX)) {
            errors.add(StringConstants.PASSWORD_DIGIT);
        }
        if (!password.matches(RegexConstants.PASSWORD_SPECIAL_CHAR_REGEX)) {
            errors.add(StringConstants.PASSWORD_SPECIAL_CHAR);
        }
        if (password.matches(RegexConstants.PASSWORD_WHITESPACE_REGEX)) {
            errors.add(StringConstants.PASSWORD_NO_SPACES);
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
