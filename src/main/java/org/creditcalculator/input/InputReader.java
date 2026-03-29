package org.creditcalculator.input;

@FunctionalInterface
public interface InputReader<T> {
    T read() throws Exception;
}
