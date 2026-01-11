package facade;

import domain.AbstractUser;
import services.*;

import java.util.List;

public class SocialFacade {
    private static volatile SocialFacade instance;

    private final FollowersManager followersManager;

    private final SessionFacade session = SessionFacade.getInstance();
    AbstractUser currentUser = session.getCurrentUser();

    private SocialFacade() {
        this.followersManager = FollowersManager.getInstance();
    }

    public static SocialFacade getInstance() {
        if (instance == null) {
            synchronized (SocialFacade.class) {
                if (instance == null) {
                    instance = new SocialFacade();
                }
            }
        }
        return instance;
    }

    public boolean followUser(String usernameToFollow) {
        if (currentUser == null) return false;
        return followersManager.follow(currentUser.getUsername(), usernameToFollow);
    }

    public boolean unfollowUser(String usernameToUnfollow) {
        if (currentUser == null) return false;
        return followersManager.unfollow(currentUser.getUsername(), usernameToUnfollow);
    }

    public List<String> getMyFollowers() {
        if (currentUser == null) return java.util.Collections.emptyList();
        return followersManager.getFollowersOf(currentUser.getUsername());
    }

    public List<String> getMyFollowing() {
        if (currentUser == null) return java.util.Collections.emptyList();
        return followersManager.getFollowingOf(currentUser.getUsername());
    }

    public boolean isFollowing(String targetUsername) {
        if (currentUser == null) return false;
        return followersManager.isFollowing(currentUser.getUsername(), targetUsername);
    }


    public List<String> searchUsers(String query) {
        return followersManager.searchUsers(query);
    }
}
