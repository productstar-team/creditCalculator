package org.creditcalculator;

import java.util.ArrayList;
import java.util.List;

public class AnnuityCalculatorWithFirstPayment implements IDiscount {
    private double principal;
    private double annualInterestRate;
    private double firstPayment;
    private int years;
    private List<Payment> payments;

    private double monthlyPayment;

    public double getFirstPayment() {
        return firstPayment;
    }

    public void setFirstPayment(double firstPayment) {
        this.firstPayment = firstPayment;
    }

    @Override
    public void setPrincipal(double principal) { this.principal = principal - firstPayment; }

    @Override
    public void setAnnualInterestRate(double annualInterestRate) { this.annualInterestRate = annualInterestRate; }

    @Override
    public void setYears(int years) { this.years = years; }

    @Override
    public void calculatePayments() {
        double monthlyRate = annualInterestRate / 12 / 100;
        var notPaidPrincipal = principal;
        monthlyPayment = notPaidPrincipal * (monthlyRate * Math.pow(1 + monthlyRate, years * 12))
                / (Math.pow(1 + monthlyRate, years * 12) - 1);
        payments = new ArrayList<>();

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
    public double getTotalInterest() {return  payments.stream().mapToDouble(Payment::getInterestPayment).sum(); }

    @Override
    public List<Payment> getPaymentsSchedule() {
        return payments;
    }

    @Override
    public double getOverPayment() {
        return monthlyPayment * years * 12 - principal;
    }
}
