package ma.aboulhoda.campings.userservice.user;

import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.config.UserInfo;
import ma.aboulhoda.campings.common.system.exception.ConflictException;
import ma.aboulhoda.campings.userservice.keycloak.KeycloakAdminClient;
import ma.aboulhoda.campings.userservice.keycloak.KeycloakRole;
import ma.aboulhoda.campings.userservice.user.util.AccountType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepo repo;
    private final KeycloakAdminClient keycloak;

    @Override
    @Transactional
    public User register(User user, String password, AccountType accountType) {
        String email = user.getEmail().trim().toLowerCase();
        if (repo.existsByEmail(email)) {
            throw new ConflictException("The email is already taken");
        }
        user.setEmail(email);

        List<KeycloakRole> roles = new ArrayList<>(List.of(KeycloakRole.CAMPER));
        if (accountType == AccountType.HOST) {
            roles.add(KeycloakRole.HOST);
        }

        String keycloakId = keycloak.createUser(user.getFirstName(), user.getLastName(), email, password, roles);
        user.setId(keycloakId);
        try {
            return repo.saveAndFlush(user);
        } catch (RuntimeException e) {
            // Keep Keycloak and the profile table consistent if the local insert fails.
            log.warn("Saving the profile of Keycloak user {} failed, removing the Keycloak account", keycloakId);
            keycloak.deleteUser(keycloakId);
            throw e;
        }
    }

    @Override
    @Transactional
    public User me() {
        UserInfo caller = UserContextHolder.getUserInfo();
        return repo.findById(caller.userId()).orElseGet(() -> repo.save(User.builder()
                .id(caller.userId())
                .email(caller.email())
                .firstName("")
                .lastName("")
                .build()));
    }

    @Override
    @Transactional
    public User update(User item) {
        User user = me();
        if (item.getFirstName() != null) {
            user.setFirstName(item.getFirstName());
        }
        if (item.getLastName() != null) {
            user.setLastName(item.getLastName());
        }
        if (item.getPhone() != null) {
            user.setPhone(item.getPhone().isBlank() ? null : item.getPhone());
        }
        if (item.getAvatarUrl() != null) {
            user.setAvatarUrl(item.getAvatarUrl().isBlank() ? null : item.getAvatarUrl());
        }
        return repo.save(user);
    }

    @Override
    public void becomeHost() {
        keycloak.assignRealmRole(UserContextHolder.userId(), KeycloakRole.HOST);
    }
}
