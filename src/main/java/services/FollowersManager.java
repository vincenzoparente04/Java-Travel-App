package services;

import persistance.dao.follow.FollowDAO;
import persistance.dao.user.UserDAO;
import persistance.factory.AbstractFactory;

import java.util.Collections;
import java.util.List;

public class FollowersManager {

    private static FollowersManager instance;

    private final FollowDAO followDAO;
    private final UserDAO userDAO;

    private FollowersManager() {
        this.followDAO = AbstractFactory.getInstance().getFollowDAO();
        this.userDAO = AbstractFactory.getInstance().getUserDAO();
    }

    public static FollowersManager getInstance() {
        if (instance == null) {
            instance = new FollowersManager();
        }
        return instance;
    }

    public boolean follow(String follower, String followee) {
        if (isBlank(follower) || isBlank(followee)) return false;
        if (follower.equals(followee)) return false; // niente self-follow
        return followDAO.follow(follower, followee);
    }

    public boolean unfollow(String follower, String followee) {
        if (isBlank(follower) || isBlank(followee)) return false;
        if (follower.equals(followee)) return false;
        return followDAO.unfollow(follower, followee);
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

    public boolean isFollowing(String follower, String followee) {
        if (isBlank(follower) || isBlank(followee)) return false;
        if (follower.equals(followee)) return false;
        return followDAO.isFollowing(follower, followee);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
