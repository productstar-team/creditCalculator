package org.creditcalculator;

import org.creditcalculator.input.InputReader;
import org.creditcalculator.input.Validator;

import java.util.Scanner;

import static org.creditcalculator.PaymentType.*;
import static org.creditcalculator.exception.PaymentTypeException.wrongPaymentType;

public class Main {
    private static Scanner SCANNER = new Scanner(System.in);

    private static double MIN_CREDIT_SUM = 30000.0;
    private static double MAX_CREDIT_SUM = 3000000.0;
    private static int MAX_CREDIT_TERM_YEARS = 5;
    private static double MIN_INTEREST_RATE = 3.0;
    private static double MAX_INTEREST_RATE = 35.0;
    private static double MIN_FIRST_PAYMENT = 15.0;
    private static double MAX_FIRST_PAYMENT = 50.0;

    public static void main(String[] args) {
        var principal = inputPrincipal();
        var years = inputYears();
        var annualInterestRate = inputAnnualInterestRate();
        var paymentType = definePaymentType();
        var firstPayment = inputFirstPayment(paymentType) / 100 * principal;

        var calculator = switch (paymentType) {
            case ANNUITY -> new AnnuityCalculator();
            case DIFFERENTIATED -> new DifferentiatedCalculator();
            case ANNUITY_WITH_FIRST_PAYMENT -> {
                var result = new AnnuityCalculatorWithFirstPayment();
                result.setFirstPayment(firstPayment);
                yield result;
            }
        };

        calculator.setPrincipal(principal);
        calculator.setAnnualInterestRate(annualInterestRate);
        calculator.setYears(years);

        calculator.calculatePayments();

        printSchedule(calculator);
    }

    private static void printSchedule(ICalculator calculator) {
        System.out.println("График платежей:");
        for (Payment payment : calculator.getPaymentsSchedule()) {
            System.out.printf("Месяц: %d, Платеж по основному долгу: %.2f, Процентный платеж: %.2f, Общий платеж: %.2f%n",
                    payment.getMonth(), payment.getPrincipalPayment(), payment.getInterestPayment(), payment.getTotalPayment());
        }

        System.out.printf("Общая сумма выплат: %.2f%n", calculator.getTotalPayment());
        System.out.printf("Общая сумма процентов: %.2f%n", calculator.getTotalInterest());
        System.out.printf("Общая сумма переплаты: %.2f%n", calculator.getOverPayment());
    }

    private static double inputPrincipal() {
        return readValue("Введите сумму долга: ",
                () -> SCANNER.nextDouble(),
                value -> value >= MIN_CREDIT_SUM && value <= MAX_CREDIT_SUM,
                String.format("Ошибка: сумма должна быть от %.2f до %.2f. Попробуйте снова.",
                        MIN_CREDIT_SUM, MAX_CREDIT_SUM)
        );
    }

    private static int inputYears() {
        return readValue(
                "Введите срок кредита в годах: ",
                () -> SCANNER.nextInt(),
                value -> value >= 1 && value <= MAX_CREDIT_TERM_YEARS,
                String.format("Ошибка: срок должен быть от %d до %d лет. Попробуйте снова.",
                        1, MAX_CREDIT_TERM_YEARS)
        );
    }

    private static double inputAnnualInterestRate() {
        return readValue("Введите процентную ставку: ",
                () -> SCANNER.nextDouble(),
                value -> value >= MIN_INTEREST_RATE && value <= MAX_INTEREST_RATE,
                String.format("Ошибка: процентная ставка должна быть от %.2f%% до %.2f%%. Попробуйте снова.",
                        MIN_INTEREST_RATE, MAX_INTEREST_RATE)
        );
    }

    private static PaymentType definePaymentType() {
        int minValue = 1;
        int maxValue = 3;
        var chosenType = readValue("Выберите вид платежа (1 - аннуитетный, 2 - дифференцированный, 3 - аннуитетный с ПВ): ",
                () -> SCANNER.nextInt(),
                value -> value >= minValue && value <= maxValue,
                String.format("Ошибка: допустимы только указанные значения (от %d до %d). Попробуйте снова.",
                        minValue, maxValue)
        );

        return switch (chosenType) {
            case 1 -> ANNUITY;
            case 2 -> DIFFERENTIATED;
            case 3 -> ANNUITY_WITH_FIRST_PAYMENT;
            default -> throw wrongPaymentType(chosenType);
        };
    }

    private static double inputFirstPayment(PaymentType paymentType) {
        if (!paymentType.equals(ANNUITY_WITH_FIRST_PAYMENT)) return 0;

        return readValue("Введите процент первоначального взноса: ",
                () -> SCANNER.nextDouble(),
                value -> value >= MIN_FIRST_PAYMENT && value <= MAX_FIRST_PAYMENT,
                String.format("Ошибка: процент ПВ должен быть от %.2f%% до %.2f%%. Попробуйте снова.",
                        MIN_FIRST_PAYMENT, MAX_FIRST_PAYMENT)
        );
    }

    private static <T> T readValue(String message, InputReader<T> reader, Validator<T> validator, String errorMessage) {
        T result = null;
        boolean isValidInput = false;

        while (!isValidInput) {
            System.out.print(message);

            try {
                result = reader.read();

                if (validator.isValid(result)) {
                    isValidInput = true;
                } else {
                    System.out.println(errorMessage);
                }
            } catch (Exception e) {
                System.out.println("Ошибка: введите корректное значение. Попробуйте снова.");
                SCANNER.next();
            }
        }

        return result;
    }
}