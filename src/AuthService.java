public class AuthService {
    private static final String USER = "admin";

    private static final String PASS = "1234";

    private boolean logged = false;

    public boolean login(String username, String password) {
        logged = USER.equals(username) && PASS.equals(password);
        return logged;
    }

    public void logout() {
        logged = false;
    }
    public boolean isLogged() {
        return logged;
    }
}
