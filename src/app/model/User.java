package app.model;

public class User {
    private int id;
    private String name;
    private String email;
    private String password;
    private double income;

    public User(int id, String name, String email, String password, double income) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.income = income;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public double getIncome() { return income; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setIncome(double income) { this.income = income; }
}
