package persistance.dao.follow;

import java.util.List;

public interface FollowDAO {
    boolean follow(String followerUsername, String followeeUsername);
    boolean unfollow(String followerUsername, String followeeUsername);
    boolean isFollowing(String followerUsername, String followeeUsername);

    List<String> getFollowers(String username);
    List<String> getFollowing(String username);
}

