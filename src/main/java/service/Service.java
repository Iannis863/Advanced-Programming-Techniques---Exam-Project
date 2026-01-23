package main.java.service;

import main.java.domain.Journalist;
import main.java.domain.Keyword;
import main.java.domain.Note;
import main.java.repository.Repository;

import java.util.*;
import java.util.stream.Collectors;

public class Service {
    private Repository repository;
    private List<Journalist> journalists;
    private List<Keyword> keywords;
    private List<Note> notes;
    private List<Observer> observers = new ArrayList<>();

    public Service(Repository repository) {
        this.repository = repository;
        this.journalists = repository.loadJournalists();
        this.keywords = repository.loadKeywords();
        this.notes = repository.loadNotes();
    }

    public void addObserver(Observer observer) { observers.add(observer); }
    public void notifyObservers() { observers.forEach(Observer::update); }

    public List<Journalist> getJournalists() { return journalists; }
    public List<Keyword> getKeywords() { return keywords; }
    public List<Note> getNotes() { return notes; }

    public void addKeyword(String keyword, String journalistName) {
        Keyword keywordToAdd = new Keyword(keyword, journalistName);
        repository.addKeyword(keywordToAdd);
        keywords.add(keywordToAdd);
        notifyObservers();
    }

    public void addNote(String text, String journalistName) {
        if (text.length() < 3) {
            throw new IllegalArgumentException("Note must be at least 3 characters long");
        }
        Note note = new Note(0, text, new Date(), journalistName);
        int id = repository.addNote(note);
        if (id != -1) {
            notes.add(new Note(id, text, note.getDate(), journalistName));
            notifyObservers();
        }
    }

    public void updateNote(Note note, String newText) {
        note.setText(newText);
        repository.updateNote(note);
        notifyObservers();
    }

    public List<Note> getJournalistNotes(String journalistName) {
        return notes.stream()
                .filter(note -> note.getJournalistName().equals(journalistName))
                .sorted(Comparator.comparing(Note::getDate).reversed())
                .collect(Collectors.toList());
    }

    public List<Note> getFeedForJournalist(String journalistName) {
        Set<String> subscribedKeywords = keywords.stream()
                .filter(keyword -> keyword.getJournalistName().equals(journalistName))
                .map(Keyword::getKeyword)
                .collect(Collectors.toSet());
        return notes.stream()
                .filter(note -> {
                    String[] words = note.getText().split("[\\s.,!?;:]+");
                    for (String word : words) {
                        if (word.startsWith("#") && word.length() > 1) {
                            String keyword = word.substring(1);
                            if (subscribedKeywords.contains(keyword)) {
                                return true;
                            }
                        }
                    }
                    return false;
                })
                .sorted(Comparator.comparing(Note::getDate).reversed())
                .collect(Collectors.toList());
    }

    public List<String> getAllUniqueKeywords() {
        return notes.stream()
                .flatMap(note -> Arrays.stream(note.getText().split("[\\s.,!?;:]+")))
                .filter(word -> word.startsWith("#") && word.length() > 1)
                .map(word -> word.substring(1))
                .distinct()
                .collect(Collectors.toList());
    }

    public List<String> getKeywordsSubscribedBy(String journalistName) {
        return keywords.stream()
                .filter(keyword -> keyword.getJournalistName().equals(journalistName))
                .map(Keyword::getKeyword)
                .collect(Collectors.toList());
    }
}