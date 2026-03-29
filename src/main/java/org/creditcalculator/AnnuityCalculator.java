package org.creditcalculator;

import java.util.ArrayList;
import java.util.List;

public class AnnuityCalculator implements ICalculator {
    private double principal;
    private double annualInterestRate;
    private int years;
    private List<Payment> payments;

    private double monthlyPayment;

    @Override
    public void setPrincipal(double principal) { this.principal = principal; }

    @Override
    public void setAnnualInterestRate(double annualInterestRate) { this.annualInterestRate = annualInterestRate; }

    @Override
    public void setYears(int years) { this.years = years; }

    @Override
    public void calculatePayments() {
        double monthlyRate = annualInterestRate / 12 / 100;
        monthlyPayment = principal * (monthlyRate * Math.pow(1 + monthlyRate, years * 12)) / (Math.pow(1 + monthlyRate, years * 12) - 1);
        payments = new ArrayList<>();

        var notPaidPrincipal = principal;
        for (int month = 1; month <= years * 12; month++) {
            double interestPayment = notPaidPrincipal * monthlyRate;
            double principalPayment = monthlyPayment - interestPayment;
            notPaidPrincipal -= principalPayment;

            payments.add(new Payment(month, principalPayment, interestPayment));
        }
    }

    @Override
    public double getTotalPayment() {
        return payments.stream().mapToDouble(Payment::getTotalPayment).sum();
    }

    @Override
    public double getTotalInterest() {
        return payments.stream().mapToDouble(Payment::getInterestPayment).sum();
    }

    @Override
    public List<Payment> getPaymentsSchedule() {
        return payments;
    }

    @Override
    public double getOverPayment() {
        return monthlyPayment * years * 12 - principal;
    }
}
