package app.model;

import java.time.LocalDate;

public class Received {

    private int id;
    private int userId;
    private double amount;
    private String category;
    private String source;   // renamed from note → source
    private LocalDate date;

    public Received() {}

    public Received(int id, int userId, double amount, String category, String source, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.amount = amount;
        this.category = category;
        this.source = source;
        this.date = date;
    }

    public Received(int userId, double amount, String category, String source, LocalDate date) {
        this.userId = userId;
        this.amount = amount;
        this.category = category;
        this.source = source;
        this.date = date;
    }

    // --- GETTERS & SETTERS --- //

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSource() {     // renamed
        return source;
    }

    public void setSource(String source) {   // renamed
        this.source = source;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "Received{" +
                "id=" + id +
                ", userId=" + userId +
                ", amount=" + amount +
                ", category='" + category + '\'' +
                ", source='" + source + '\'' +
                ", date=" + date +
                '}';
    }
}
