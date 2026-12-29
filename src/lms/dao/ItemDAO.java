package lms.dao;

import lms.exception.DataAccessException;
import lms.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    public void insert(LibraryItem item) {
        String sql = "INSERT INTO items (id, type, title, detail) VALUES (?, ?, ?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getId());
            ps.setString(2, item.getClass().getSimpleName());
            ps.setString(3, item.getTitle());
            ps.setString(4, detailOf(item));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save item " + item.getId(), e);
        }
    }

    public List<LibraryItem> findAll() {
        String sql = "SELECT id, type, title, detail FROM items ORDER BY id";
        List<LibraryItem> items = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(toItem(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load items", e);
        }
        return items;
    }

    private String detailOf(LibraryItem item) {
        if (item instanceof Book b) return b.getAuthor();
        if (item instanceof DVD d) return String.valueOf(d.getDurationMinutes());
        if (item instanceof Magazine m) return String.valueOf(m.getIssueNumber());
        throw new IllegalArgumentException("Unknown item type");
    }

    private LibraryItem toItem(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String title = rs.getString("title");
        String detail = rs.getString("detail");
        return switch (rs.getString("type")) {
            case "Book" -> new Book(id, title, detail);
            case "DVD" -> new DVD(id, title, Integer.parseInt(detail));
            case "Magazine" -> new Magazine(id, title, Integer.parseInt(detail));
            default -> throw new IllegalStateException("Unknown item type");
        };
    }
}