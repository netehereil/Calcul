package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistoryEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private String expression;
    private double result;
    private LocalDateTime timestamp;

    public HistoryEntry(String expression, double result) {
        this.expression = expression;
        this.result = result;
        this.timestamp = LocalDateTime.now();
    }

    public String getExpression() {
        return expression;
    }

    public double getResult() {
        return result;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("[%s] %s = %.10f",
                timestamp.format(formatter), expression, result);
    }

    public String toFileString() {
        return String.format("%s = %.10f", expression, result);
    }
}