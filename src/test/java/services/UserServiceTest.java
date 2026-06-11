package services;

import at.favre.lib.crypto.bcrypt.BCrypt;
import domain.User;
import domain.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import persistance.dao.user.UserDAO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDAO userDAO;

    private UserService service() {
        return new UserService(userDAO);
    }

    private static String bcrypt(String password) {
        return BCrypt.withDefaults().hashToString(4, password.toCharArray());
    }

    private static User user(String username, String password) {
        return new User(username, password, UserRole.CUSTOMER, "a@b.it", "Italy");
    }

    @Test
    void loginVerifiesBcryptHash() {
        when(userDAO.getByUsername("anna")).thenReturn(user("anna", bcrypt("secret")));

        assertNotNull(service().login("anna", "secret"));
        assertNull(service().login("anna", "wrong"));
        verify(userDAO, never()).updatePassword(anyString(), anyString());
    }

    @Test
    void loginUpgradesLegacyPlaintextPassword() {
        when(userDAO.getByUsername("legacy")).thenReturn(user("legacy", "1234"));

        assertNotNull(service().login("legacy", "1234"));

        ArgumentCaptor<String> hash = ArgumentCaptor.forClass(String.class);
        verify(userDAO).updatePassword(eq("legacy"), hash.capture());
        assertTrue(hash.getValue().startsWith("$2a$"), "stored value should be re-hashed with bcrypt");
    }

    @Test
    void loginRejectsWrongPlaintextWithoutUpgrading() {
        when(userDAO.getByUsername("legacy")).thenReturn(user("legacy", "1234"));

        assertNull(service().login("legacy", "wrong"));
        verify(userDAO, never()).updatePassword(anyString(), anyString());
    }

    @Test
    void loginRejectsUnknownUserAndBlankInput() {
        assertNull(service().login("ghost", "x"));
        assertNull(service().login("", "x"));
        assertNull(service().login("x", ""));
    }

    @Test
    void registerHashesPasswordAndRejectsDuplicates() {
        when(userDAO.getByUsername("new")).thenReturn(null);

        assertTrue(service().register("new", "secret", UserRole.CUSTOMER, "n@s.it", "Italy"));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userDAO).add(saved.capture());
        assertTrue(saved.getValue().getPassword().startsWith("$2a$"));

        when(userDAO.getByUsername("taken")).thenReturn(user("taken", "x"));
        assertEquals(false, service().register("taken", "secret", UserRole.CUSTOMER, "n@s.it", "Italy"));
    }

    @Test
    void changePasswordRequiresCorrectCurrentPassword() {
        when(userDAO.getByUsername("anna")).thenReturn(user("anna", bcrypt("old")));

        assertNotNull(service().changePassword("anna", "wrong", "newpass"));
        verify(userDAO, never()).updatePassword(anyString(), anyString());

        assertNull(service().changePassword("anna", "old", "newpass"));
        verify(userDAO).updatePassword(eq("anna"), any());
    }

    @Test
    void updateProfileValidatesEmailAndCountry() {
        assertNotNull(service().updateProfile("anna", "not-an-email", "Italy"));
        assertNotNull(service().updateProfile("anna", "a@b.it", " "));

        assertNull(service().updateProfile("anna", "a@b.it", "Italy"));
        verify(userDAO).updateProfile("anna", "a@b.it", "Italy");
    }
}
