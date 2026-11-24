package ma.enset.security;

import java.util.List;
import java.util.Map;

/**
 *
 * @author Yousef ELHAID
 */
public class SecurityContext {

    // Démo : mots de passe en clair. En vrai, on garde un hash (par exemple BCrypt).
    private static final Map<String, User> USERS = Map.of(
            "root", new User("root", "1234", List.of("ADMIN", "USER")),
            "user1", new User("user1", "1234", List.of("USER")));

    // volatile : l'utilisateur courant est lu par plusieurs threads
    private static volatile User currentUser;

    private SecurityContext() {
    }

    public static void authenticate(String username, String password) {
        User u = USERS.get(username);
        if (u == null || !u.password().equals(password)) {
            currentUser = null;
            throw new SecurityException("Authentification refusée : identifiants incorrects");
        }
        currentUser = u;
    }

    public static void logout() {
        currentUser = null;
    }

    public static boolean isAuthenticated() {
        return currentUser != null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean hasAnyRole(String... roles) {
        User u = currentUser;
        if (u == null) {
            return false;
        }
        for (String r : roles) {
            if (u.roles().contains(r)) {
                return true;
            }
        }
        return false;
    }
}
