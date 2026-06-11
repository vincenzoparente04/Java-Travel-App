package services;

import persistance.dao.follow.FollowDAO;
import persistance.dao.user.UserDAO;

import java.util.Collections;
import java.util.List;

public class SocialService {

    private final FollowDAO followDAO;
    private final UserDAO userDAO;

    public SocialService(FollowDAO followDAO, UserDAO userDAO) {
        this.followDAO = followDAO;
        this.userDAO = userDAO;
    }

    public boolean follow(String follower, String followee) {
        if (isBlank(follower) || isBlank(followee)) return false;
        if (follower.equals(followee)) return false;
        return followDAO.follow(follower, followee);
    }

    public boolean unfollow(String follower, String followee) {
        if (isBlank(follower) || isBlank(followee)) return false;
        if (follower.equals(followee)) return false;
        return followDAO.unfollow(follower, followee);
    }

    public boolean isFollowing(String follower, String followee) {
        if (isBlank(follower) || isBlank(followee)) return false;
        if (follower.equals(followee)) return false;
        return followDAO.isFollowing(follower, followee);
    }

    public List<String> getFollowersOf(String username) {
        if (isBlank(username)) return Collections.emptyList();
        return followDAO.getFollowers(username);
    }

    public List<String> getFollowingOf(String username) {
        if (isBlank(username)) return Collections.emptyList();
        return followDAO.getFollowing(username);
    }

    public List<String> searchUsers(String query) {
        return userDAO.searchUsernames(query, 20);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
