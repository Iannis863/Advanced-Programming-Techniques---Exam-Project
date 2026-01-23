package main.java.repository;

import main.java.domain.Journalist;
import main.java.domain.Keyword;
import main.java.domain.Note;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class Repository {
    private String url = "jdbc:sqlite:identifier.sqlite";
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public List<Journalist> loadJournalists() {
        List<Journalist> list = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
             ResultSet resultSet = connection.createStatement().executeQuery("SELECT * FROM journalists")) {
            while (resultSet.next()) {
                list.add(new Journalist(resultSet.getString("name")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Keyword> loadKeywords() {
        List<Keyword> list = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
             ResultSet resultSet = connection.createStatement().executeQuery("SELECT * FROM keywords")) {
            while (resultSet.next()) {
                list.add(new Keyword(resultSet.getString("keyword"), resultSet.getString("journalist")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Note> loadNotes() {
        List<Note> list = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
             ResultSet resultSet = connection.createStatement().executeQuery("SELECT * FROM notes")) {
            while (resultSet.next()) {
                java.util.Date date;
                try {
                    String dateStr = resultSet.getString("date");
                    date = dateFormat.parse(dateStr);
                } catch (Exception e) {
                    date = new java.util.Date();
                }
                list.add(new Note(resultSet.getInt("id"), resultSet.getString("text"), date, resultSet.getString("journalist")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public void addKeyword(Keyword k) {
        String sql = "INSERT INTO keywords (keyword, journalist) VALUES (?, ?)";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, k.getKeyword());
            preparedStatement.setString(2, k.getJournalistName());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int addNote(Note n) {
        String sql = "INSERT INTO notes (text, date, journalist) VALUES (?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, n.getText());
            preparedStatement.setString(2, dateFormat.format(n.getDate()));
            preparedStatement.setString(3, n.getJournalistName());
            preparedStatement.executeUpdate();
            ResultSet resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public void updateNote(Note n) {
        String sql = "UPDATE notes SET text = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, n.getText());
            preparedStatement.setInt(2, n.getId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}