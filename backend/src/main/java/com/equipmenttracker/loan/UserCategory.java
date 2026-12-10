package com.equipmenttracker.loan;

public enum UserCategory {
    STUDENT(2, 7),
    STAFF(5, 14);

    private final int maxActiveLoans;
    private final int maxLoanDays;

    UserCategory(int maxActiveLoans, int maxLoanDays) {
        this.maxActiveLoans = maxActiveLoans;
        this.maxLoanDays = maxLoanDays;
    }

    public int getMaxActiveLoans() {
        return maxActiveLoans;
    }

    public int getMaxLoanDays() {
        return maxLoanDays;
    }
}