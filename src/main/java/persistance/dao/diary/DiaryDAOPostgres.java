package persistance.dao.diary;

import domain.AbstractDiary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import persistance.DataAccessException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DiaryDAOPostgres implements DiaryDAO {

    private static final Logger log = LoggerFactory.getLogger(DiaryDAOPostgres.class);

    private final DataSource dataSource;

    public DiaryDAOPostgres(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static AbstractDiary mapRow(ResultSet rs) throws SQLException {
        return new AbstractDiary(
                rs.getInt("id"),
                rs.getString("diaryTitle"),
                rs.getString("diaryContent"),
                rs.getObject("initialDate", LocalDate.class),
                rs.getObject("lastModifiedDate", LocalDate.class),
                rs.getString("userID")
        );
    }

    @Override
    public List<AbstractDiary> getAllDiaries(String userID) {
        List<AbstractDiary> diaries = new ArrayList<>();
        String sql = "SELECT * FROM diary WHERE userID = ? ORDER BY lastModifiedDate DESC";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userID);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    diaries.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load diaries for {}", userID, e);
            throw new DataAccessException("Failed to load diaries for " + userID, e);
        }
        return diaries;
    }

    @Override
    public AbstractDiary getDiaryById(int id, String userID) {
        String sql = "SELECT * FROM diary WHERE id = ? AND userID = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setString(2, userID);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            log.error("Failed to load diary {} for {}", id, userID, e);
            throw new DataAccessException("Failed to load diary " + id, e);
        }
    }

    @Override
    public void addDiary(AbstractDiary diary) {
        String sql = "INSERT INTO diary (diaryTitle, diaryContent, initialDate, lastModifiedDate, userID) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, diary.getDiaryTitle());
            stmt.setString(2, diary.getDiaryContent());
            stmt.setObject(3, diary.getInitialDate());
            stmt.setObject(4, diary.getLastModifiedDate());
            stmt.setString(5, diary.getUserID());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    diary.setID(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to insert diary for {}", diary.getUserID(), e);
            throw new DataAccessException("Failed to insert diary", e);
        }
    }

    @Override
    public void updateDiary(AbstractDiary diary) {
        String sql = "UPDATE diary SET diaryContent = ?, lastModifiedDate = ? WHERE id = ? AND userID = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, diary.getDiaryContent());
            stmt.setObject(2, diary.getLastModifiedDate());
            stmt.setInt(3, diary.getId());
            stmt.setString(4, diary.getUserID());
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to update diary {}", diary.getId(), e);
            throw new DataAccessException("Failed to update diary " + diary.getId(), e);
        }
    }

    @Override
    public void deleteDiary(int id, String userID) {
        String sql = "DELETE FROM diary WHERE id = ? AND userID = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setString(2, userID);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to delete diary {}", id, e);
            throw new DataAccessException("Failed to delete diary " + id, e);
        }
    }
}
