package main.java.domain;

public class Journalist {
    private String name;

    public Journalist(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    @Override
    public String toString() {
        return name;
    }
}