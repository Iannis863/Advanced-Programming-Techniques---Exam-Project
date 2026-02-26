package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import main.java.domain.Journalist;
import main.java.domain.Note;
import main.java.service.Observer;
import main.java.service.Service;

import java.util.List;
import java.util.stream.Collectors;

public class JournalistController implements Observer {
    @FXML private ListView<Note> feedList;
    @FXML private ListView<Note> notesList;
    @FXML private ListView<String> keywordList;
    @FXML private TextField noteTextField;
    @FXML private TextField keywordSearchField;
    @FXML private ListView<String> keywordSuggestions;

    private Journalist journalist;
    private Service service;

    public void init(Journalist journalist, Service service) {
        this.journalist = journalist;
        this.service = service;
        this.service.addObserver(this);

        keywordSearchField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateKeywordSuggestions(newValue);
        });

        notesList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                noteTextField.setText(newVal.getText());
            }
        });

        update();
    }

    @Override
    public void update() {
        feedList.setItems(FXCollections.observableArrayList(service.getFeedForJournalist(journalist.getName())));
        notesList.setItems(FXCollections.observableArrayList(service.getJournalistNotes(journalist.getName())));
        keywordList.setItems(FXCollections.observableArrayList(service.getKeywordsSubscribedBy(journalist.getName())));
    }

    private void updateKeywordSuggestions(String text) {
        if (text == null || text.isEmpty()) {
            keywordSuggestions.setVisible(false);
            keywordSuggestions.setManaged(false);
            return;
        }

        List<String> suggestions = service.getAllUniqueKeywords().stream()
                .filter(keyword -> keyword.toLowerCase().contains(text.toLowerCase()))
                .collect(Collectors.toList());

        if (suggestions.isEmpty()) {
            keywordSuggestions.setVisible(false);
            keywordSuggestions.setManaged(false);
        } else {
            keywordSuggestions.setItems(FXCollections.observableArrayList(suggestions));
            keywordSuggestions.setVisible(true);
            keywordSuggestions.setManaged(true);
        }
    }

    @FXML
    public void handleAddNote() {
        String text = noteTextField.getText();
        try {
            service.addNote(text, journalist.getName());
            noteTextField.clear();
        } catch (IllegalArgumentException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void handleUpdateNote() {
        Note selected = notesList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            String newText = noteTextField.getText();
            try {
                if (newText.length() < 3) throw new IllegalArgumentException("Note must be at least 3 characters long");
                service.updateNote(selected, newText);
            } catch (IllegalArgumentException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
                alert.showAndWait();
            }
        }
    }

    @FXML
    public void handleSubscribe() {
        String selectedKeyword = keywordSuggestions.getSelectionModel().getSelectedItem();
        if (selectedKeyword == null) {
            selectedKeyword = keywordSearchField.getText();
        }

        if (selectedKeyword != null && !selectedKeyword.isEmpty()) {
            List<String> alreadySubscribed = service.getKeywordsSubscribedBy(journalist.getName());
            if (!alreadySubscribed.contains(selectedKeyword)) {
                service.addKeyword(selectedKeyword, journalist.getName());
            }
            keywordSearchField.clear();
            keywordSuggestions.setVisible(false);
            keywordSuggestions.setManaged(false);
        }
    }
}

// change
