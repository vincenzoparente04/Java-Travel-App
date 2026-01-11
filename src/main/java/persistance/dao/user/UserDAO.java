package persistance.dao.user;

import domain.AbstractUser;

import java.util.List;

public interface UserDAO
{
    AbstractUser getByUsername(String username);
    List<AbstractUser> getUsers();
    void add(AbstractUser user);
    void update(AbstractUser user);
    void delete(String username);
    List<String> searchUsernames(String query, int limit);
}
