package services;

import domain.Post;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import persistance.dao.post.PostDAO;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class FeedServiceTest {

    @Mock
    private PostDAO postDAO;

    private FeedService service() {
        return new FeedService(postDAO);
    }

    @Test
    void createPostValidatesContent() {
        assertNotNull(service().createPost("anna", "  "));
        assertNotNull(service().createPost("anna", null));
        assertNotNull(service().createPost("anna", "x".repeat(FeedService.MAX_POST_LENGTH + 1)));
        verify(postDAO, never()).create(anyString(), anyString());

        assertNull(service().createPost("anna", "Hello from Rome!"));
        verify(postDAO).create("anna", "Hello from Rome!");
    }

    @Test
    void createPostTrimsContent() {
        assertNull(service().createPost("anna", "  spaced out  "));
        verify(postDAO).create("anna", "spaced out");
    }

    @Test
    void toggleLikeFlipsStateAndCount() {
        Post post = new Post(1, "bob", "ciao", LocalDateTime.now(), 0, false);

        service().toggleLike(post, "anna");
        verify(postDAO).like(1, "anna");
        assertTrue(post.isLikedByMe());
        assertEquals(1, post.getLikeCount());

        service().toggleLike(post, "anna");
        verify(postDAO).unlike(1, "anna");
        assertFalse(post.isLikedByMe());
        assertEquals(0, post.getLikeCount());
    }

    @Test
    void deleteDelegatesWithAuthor() {
        service().deleteOwn(7, "anna");
        verify(postDAO).deleteOwn(7, "anna");
    }
}
