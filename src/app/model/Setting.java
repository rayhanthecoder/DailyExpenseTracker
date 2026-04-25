package app.model;

public class Setting {
    private int userId;
    private boolean savingEnabled;
    private double monthlyIncome;

    public Setting(int userId, boolean savingEnabled, double monthlyIncome) {
        this.userId = userId;
        this.savingEnabled = savingEnabled;
        this.monthlyIncome = monthlyIncome;
    }

    public int getUserId() { return userId; }
    public boolean isSavingEnabled() { return savingEnabled; }
    public double getMonthlyIncome() { return monthlyIncome; }

    public void setSavingEnabled(boolean s) { this.savingEnabled = s; }
    public void setMonthlyIncome(double m) { this.monthlyIncome = m; }
}
