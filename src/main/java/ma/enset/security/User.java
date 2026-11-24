package ma.enset.security;

import java.util.List;

/**
 *
 * @author Yousef ELHAID
 */
public record User(String username, String password, List<String> roles) {
}
