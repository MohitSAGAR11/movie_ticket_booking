package model;

import java.util.UUID;

public class Theatre {
    private UUID id;
    private String name;
    private String address;
    private UUID cityId;

    public Theatre(String name, String address, UUID cityId) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.address = address;
        this.cityId = cityId;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCityId() {
        return cityId;
    }

    public String getCity() {
        return cityId.toString();
    }

    public String getName() {
        return name;
    }
}
