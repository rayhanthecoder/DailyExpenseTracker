package app.model;

public class SummaryItem {

    private String date;
    private String category;
    private String description;
    private double amount;

    public SummaryItem(String date, String category, String description, double amount) {
        this.date = date;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    public String getDate() { return date; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
}
