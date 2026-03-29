package org.creditcalculator.input;

@FunctionalInterface
public interface Validator<T> {
    boolean isValid(T value) throws Exception;
}
