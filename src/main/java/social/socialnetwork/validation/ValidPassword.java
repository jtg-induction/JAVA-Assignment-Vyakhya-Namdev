package social.socialnetwork.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;
import social.socialnetwork.constants.StringConstants;

@Documented
@Constraint(validatedBy = PasswordValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassword {
    String message() default StringConstants.PASSWORD_INVALID;
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
