package model;

import java.util.UUID;

public class Screen {
    private UUID id;
    private String name;
    private UUID theatreId;
    private int totalSeats;

    public Screen(String name, UUID theatreId, int totalSeats) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.theatreId = theatreId;
        this.totalSeats = totalSeats;
    }

    public UUID getId() { return id; }
}
