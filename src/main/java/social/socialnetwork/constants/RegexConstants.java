package social.socialnetwork.constants;

public final class RegexConstants {
    private RegexConstants(){

    }
    public static final String CONTACT_NUMBER_REGEX="^\\+[1-9]\\d{6,14}$";
    public static final String PASSWORD_UPPERCASE_REGEX = ".*[A-Z].*";
    public static final String PASSWORD_LOWERCASE_REGEX = ".*[a-z].*";
    public static final String PASSWORD_DIGIT_REGEX = ".*[0-9].*";
    public static final String PASSWORD_SPECIAL_CHAR_REGEX = ".*[@$!%*?&#^()_+=\\-].*";
    public static final String PASSWORD_WHITESPACE_REGEX = ".*\\s.*";
}
