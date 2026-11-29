package managers;

public class AuthService
{
    private final String validUsername;
    private final String validPassword;

    public AuthService()
    {
        this.validUsername = "admin";
        this.validPassword = "admin123";
    }

    public boolean login(String username, String password)
    {
        return validUsername.equals(username) && validPassword.equals(password);
    }
}
