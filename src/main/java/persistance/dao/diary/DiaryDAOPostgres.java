package persistance.dao.diary;

import domain.AbstractDiary;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DiaryDAOPostgres implements DiaryDAO {

    private final Connection connection;

    public DiaryDAOPostgres(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<AbstractDiary> getAllDiaries(String userID) {
        List<AbstractDiary> diaries = new ArrayList<>();

        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT * FROM diary Where userID = ? ORDER BY lastModifiedDate DESC"
            );
            stmt.setString(1, userID);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                diaries.add(new AbstractDiary(
                        rs.getInt("id"),
                        rs.getString("diaryTitle"),
                        rs.getString("diaryContent"),
                        rs.getObject("initialDate", LocalDate.class),
                        rs.getObject("lastModifiedDate", LocalDate.class),
                        rs.getString("userID")
                ));
            }

        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return diaries;
    }

    @Override
    public AbstractDiary getDiaryById(int id, String userID) {

        AbstractDiary diary = null;

        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT * FROM diary WHERE id = ? and userID = ?"
            );
            stmt.setInt(1, id);
            stmt.setString(2, userID);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                diary = new AbstractDiary(
                        rs.getInt("id"),
                        rs.getString("diaryTitle"),
                        rs.getString("diaryContent"),
                        rs.getObject("initialDate", LocalDate.class),
                        rs.getObject("lastModifiedDate", LocalDate.class),
                        rs.getString("userID")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return diary;
    }

    @Override
    public void addDiary(AbstractDiary diary) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "INSERT INTO diary (diaryTitle, diaryContent, initialDate, lastModifiedDate, userID) VALUES (?, ?, ?, ?, ?)", java.sql.Statement.RETURN_GENERATED_KEYS
            );
            stmt.setString(1, diary.getDiaryTitle());
            stmt.setString(2, diary.getDiaryContent());
            stmt.setObject(3, diary.getInitialDate());
            stmt.setObject(4, diary.getLastModifiedDate());
            stmt.setString(5, diary.getUserID());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        diary.setID(generatedId);
                        System.out.println("Diary added with ID: " + generatedId);
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public void updateDiary(AbstractDiary diary) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "UPDATE diary SET diaryContent=?, lastModifiedDate=? WHERE id=? and userID=?"
            );
            stmt.setString(1, diary.getDiaryContent());
            stmt.setObject(2, diary.getLastModifiedDate());
            stmt.setString(4, diary.getUserID());
            stmt.setInt(3, diary.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteDiary(int id, String userID) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "DELETE FROM diary WHERE id=? and userID=?"
            );
            stmt.setInt(1, id);
            stmt.setString(2, userID);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
