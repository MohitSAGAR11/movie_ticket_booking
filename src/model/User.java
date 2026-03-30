package model;

import java.util.UUID;

public class User {
    private UUID id;
    private String name;
    private String email;
    private String phone;
    private double walletBalance;

    public User(String name, String email) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.walletBalance = 0.0;
    }

    public UUID getId() { return id; }
    public void addBalance(double amount) { this.walletBalance += amount; }
    public boolean deductBalance(double amount) {
        if (walletBalance >= amount) {
            walletBalance -= amount;
            return true;
        }
        return false;
    }
}
