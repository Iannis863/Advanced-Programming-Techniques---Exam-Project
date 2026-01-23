package main.java.domain;

public class Keyword {
    private String keyword;
    private String journalistName;

    public Keyword(String keyword, String journalistName) {
        this.keyword = keyword;
        this.journalistName = journalistName;
    }

    public String getKeyword() {
        return keyword;
    }

    public String getJournalistName() {
        return journalistName;
    }

    @Override
    public String toString() {
        return keyword;
    }
}