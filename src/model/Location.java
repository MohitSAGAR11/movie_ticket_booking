package model;

import java.util.UUID;

public class Location {
    private UUID id;
    private String name;
    private String state;

    public Location(String name, String state) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.state = state;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
}
