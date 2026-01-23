package main.java.domain;
import java.util.Date;

public class Note {
    private int id;
    private String text;
    private Date date;
    private String journalistName;

    public Note(int id, String text, Date date, String journalistName) {
        this.id = id;
        this.text = text;
        this.date = date;
        this.journalistName = journalistName;
    }

    public int getId() { return id; }
    public String getText() { return text; }
    public Date getDate() { return date; }
    public String getJournalistName() { return journalistName; }

    public void setText(String text) { this.text = text; }

    @Override
    public String toString() {
        return journalistName + ": " + text + " (" + date + ")";
    }
}
