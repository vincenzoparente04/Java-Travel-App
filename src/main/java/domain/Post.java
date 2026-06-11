package domain;

import java.time.LocalDateTime;

public class Post {
    private final long id;
    private final String author;
    private final String content;
    private final LocalDateTime createdAt;
    private int likeCount;
    private boolean likedByMe;

    public Post(long id, String author, String content, LocalDateTime createdAt,
                int likeCount, boolean likedByMe) {
        this.id = id;
        this.author = author;
        this.content = content;
        this.createdAt = createdAt;
        this.likeCount = likeCount;
        this.likedByMe = likedByMe;
    }

    public long getId() { return id; }
    public String getAuthor() { return author; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public int getLikeCount() { return likeCount; }
    public boolean isLikedByMe() { return likedByMe; }

    public void setLiked(boolean liked) {
        if (liked == likedByMe) return;
        likedByMe = liked;
        likeCount += liked ? 1 : -1;
    }
}
