package ma.aboulhoda.campings.userservice.user;

import ma.aboulhoda.campings.userservice.user.util.AccountType;

public interface UserService {
    /** Creates the account in Keycloak (credentials and roles) and stores the profile. */
    User register(User user, String password, AccountType accountType);

    /** Returns the caller's profile, creating it from the token claims on first use. */
    User me();

    User update(User item);

    /** Grants the HOST role in Keycloak. The caller must refresh their token to use it. */
    void becomeHost();
}
