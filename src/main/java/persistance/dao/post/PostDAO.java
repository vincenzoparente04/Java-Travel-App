package persistance.dao.post;

import domain.Post;

import java.util.List;

public interface PostDAO {
    void create(String author, String content);

    /** Deletes the post only if it belongs to the given author. */
    void deleteOwn(long postId, String author);

    void like(long postId, String username);

    void unlike(long postId, String username);

    /**
     * The feed for a user: their own posts plus posts of everyone they follow,
     * newest first, with like count and whether the user already liked each post.
     */
    List<Post> feed(String username, int limit, int offset);
}
