package services;

import domain.Post;
import persistance.dao.post.PostDAO;

import java.util.List;

public class FeedService {

    public static final int MAX_POST_LENGTH = 500;
    private static final int PAGE_SIZE = 50;

    private final PostDAO postDAO;

    public FeedService(PostDAO postDAO) {
        this.postDAO = postDAO;
    }

    /**
     * @return null on success, otherwise a user-facing error message.
     */
    public String createPost(String author, String content) {
        if (content == null || content.isBlank()) {
            return "Write something before posting";
        }
        if (content.length() > MAX_POST_LENGTH) {
            return "Posts are limited to " + MAX_POST_LENGTH + " characters";
        }
        postDAO.create(author, content.trim());
        return null;
    }

    public List<Post> getFeed(String username) {
        return postDAO.feed(username, PAGE_SIZE, 0);
    }

    public void toggleLike(Post post, String username) {
        if (post.isLikedByMe()) {
            postDAO.unlike(post.getId(), username);
            post.setLiked(false);
        } else {
            postDAO.like(post.getId(), username);
            post.setLiked(true);
        }
    }

    public void deleteOwn(long postId, String author) {
        postDAO.deleteOwn(postId, author);
    }
}
