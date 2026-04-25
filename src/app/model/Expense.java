package app.model;

public class Expense {
    private int id;
    private int userId;
    private String category;
    private String description;
    private double amount;
    private String date; // YYYY-MM-DD

    public Expense(int id, int userId, String category, String description, double amount, String date) {
        this.id = id;
        this.userId = userId;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.date = date;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }

    public void setCategory(String c) { this.category = c; }
    public void setDescription(String d) { this.description = d; }
    public void setAmount(double a) { this.amount = a; }
    public void setDate(String d) { this.date = d; }
}
