package social.socialnetwork.constants;

public final class StringConstants {
    private StringConstants(){

    }
    public static final String INVALID_EMAIL_FORMAT="Invalid Email Format!";
    public static final String EMAIL_REQUIRED="Email is required!";
    public static final String PASSWORD_REQUIRED="Password is required!";

    // JsonProperty constants
    public static final String OLD_PASSWORD="old_password";
    public static final String NEW_PASSWORD="new_password";
    public static final String CONFIRM_NEW_PASSWORD="confirm_new_password";
    public static final String PASSWORD_MISMATCH="New password and confirm password do not match!";

    // Error Strings
    public static  final String INVALID_PASSWORD_PROVIDED="Invalid Password Provided!";
    public static  final String OLD_PASSWORD_MATCHES="New password must be different from the old password!";
}
