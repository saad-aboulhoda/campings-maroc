package ma.aboulhoda.campings.userservice.user;

import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.config.UserInfo;
import ma.aboulhoda.campings.common.system.exception.ConflictException;
import ma.aboulhoda.campings.common.system.exception.UnauthorizedException;
import ma.aboulhoda.campings.userservice.keycloak.KeycloakAdminClient;
import ma.aboulhoda.campings.userservice.keycloak.KeycloakRole;
import ma.aboulhoda.campings.userservice.user.util.AccountType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepo repo;
    @Mock
    private KeycloakAdminClient keycloak;
    @InjectMocks
    private UserServiceImpl userService;

    @AfterEach
    void clearContext() {
        UserContextHolder.clear();
    }

    private static User newUser() {
        return User.builder().firstName("Amina").lastName("Idrissi").email("  Amina@Example.com ").build();
    }

    @Test
    void registerCreatesTheKeycloakAccountAndStoresTheProfileUnderItsId() {
        when(repo.existsByEmail("amina@example.com")).thenReturn(false);
        when(keycloak.createUser("Amina", "Idrissi", "amina@example.com", "s3cret-pass", List.of(KeycloakRole.CAMPER)))
                .thenReturn("kc-1");
        when(repo.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.register(newUser(), "s3cret-pass", AccountType.CAMPER);

        assertThat(saved.getId()).isEqualTo("kc-1");
        assertThat(saved.getEmail()).isEqualTo("amina@example.com");
    }

    @Test
    void hostAccountsGetBothRoles() {
        when(repo.existsByEmail(anyString())).thenReturn(false);
        when(keycloak.createUser(anyString(), anyString(), anyString(), anyString(), any())).thenReturn("kc-2");
        when(repo.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.register(newUser(), "s3cret-pass", AccountType.HOST);

        verify(keycloak).createUser("Amina", "Idrissi", "amina@example.com", "s3cret-pass",
                List.of(KeycloakRole.CAMPER, KeycloakRole.HOST));
    }

    @Test
    void registerRejectsATakenEmailBeforeCallingKeycloak() {
        when(repo.existsByEmail("amina@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(newUser(), "s3cret-pass", AccountType.CAMPER))
                .isInstanceOf(ConflictException.class);
        verify(keycloak, never()).createUser(anyString(), anyString(), anyString(), anyString(), any());
    }

    @Test
    void registerRemovesTheKeycloakAccountWhenTheProfileCannotBeSaved() {
        when(repo.existsByEmail(anyString())).thenReturn(false);
        when(keycloak.createUser(anyString(), anyString(), anyString(), anyString(), any())).thenReturn("kc-3");
        when(repo.saveAndFlush(any(User.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> userService.register(newUser(), "s3cret-pass", AccountType.CAMPER))
                .isInstanceOf(DataIntegrityViolationException.class);
        verify(keycloak).deleteUser("kc-3");
    }

    @Test
    void meCreatesTheProfileOnFirstUseFromTheTokenIdentity() {
        UserContextHolder.setUserInfo(new UserInfo("kc-4", "sara@example.com", Set.of("ROLE_CAMPER")));
        when(repo.findById("kc-4")).thenReturn(Optional.empty());
        when(repo.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User me = userService.me();

        assertThat(me.getId()).isEqualTo("kc-4");
        assertThat(me.getEmail()).isEqualTo("sara@example.com");
    }

    @Test
    void updateOnlyChangesTheFieldsThatAreSent() {
        UserContextHolder.setUserInfo(new UserInfo("kc-5", "omar@example.com", Set.of("ROLE_CAMPER")));
        User existing = User.builder().id("kc-5").firstName("Omar").lastName("Benali").phone("+212600000000").build();
        when(repo.findById("kc-5")).thenReturn(Optional.of(existing));
        when(repo.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User updated = userService.update(User.builder().lastName("Bennani").phone("").build());

        assertThat(updated.getFirstName()).isEqualTo("Omar");
        assertThat(updated.getLastName()).isEqualTo("Bennani");
        assertThat(updated.getPhone()).isNull();
    }

    @Test
    void becomeHostAssignsTheHostRealmRole() {
        UserContextHolder.setUserInfo(new UserInfo("kc-6", "nadia@example.com", Set.of("ROLE_CAMPER")));

        userService.becomeHost();

        verify(keycloak).assignRealmRole("kc-6", KeycloakRole.HOST);
    }

    @Test
    void becomeHostNeedsAnAuthenticatedCaller() {
        assertThatThrownBy(() -> userService.becomeHost()).isInstanceOf(UnauthorizedException.class);
    }
}
