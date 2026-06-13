package model;

import java.util.ArrayList;
import java.util.List;

public class CalculatorModel {

    /**
     * Вычисление математического выражения
     * @param expression математическое выражение (например: "7+8*23/2,5**23")
     * @return результат вычисления
     * @throws Exception если выражение некорректно
     */
    public double calculate(String expression) throws Exception {
        // Замена запятых на точки для десятичных чисел
        String processedExpr = expression.replace(',', '.');

        // Замена ** на ^ для удобства обработки
        processedExpr = processedExpr.replace("**", "^");

        // Обработка целочисленного деления (//) и остатка (%) с сохранением для последующей обработки
        processedExpr = processedExpr.replace("//", "÷÷");

        // Парсинг и вычисление выражения
        return evaluateExpression(processedExpr);
    }

    /**
     * Основной метод вычисления выражения
     */
    private double evaluateExpression(String expression) throws Exception {
        // Удаляем все пробелы
        expression = expression.replaceAll("\\s+", "");

        // Обрабатываем скобки рекурсивно
        while (expression.contains("(")) {
            int lastOpen = findLastOpenBracket(expression);
            int closeIndex = findMatchingCloseBracket(expression, lastOpen);

            String subExpr = expression.substring(lastOpen + 1, closeIndex);
            double result = evaluateSimpleExpression(subExpr);

            expression = expression.substring(0, lastOpen) + result + expression.substring(closeIndex + 1);
        }

        return evaluateSimpleExpression(expression);
    }

    /**
     * Поиск последней открывающей скобки
     */
    private int findLastOpenBracket(String expr) {
        for (int i = expr.length() - 1; i >= 0; i--) {
            if (expr.charAt(i) == '(') {
                return i;
            }
        }
        return -1;
    }

    /**
     * Поиск соответствующей закрывающей скобки
     */
    private int findMatchingCloseBracket(String expr, int openIndex) {
        int counter = 1;
        for (int i = openIndex + 1; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '(') counter++;
            if (c == ')') counter--;
            if (counter == 0) return i;
        }
        throw new IllegalArgumentException("Не найдена закрывающая скобка");
    }

    /**
     * Вычисление выражения без скобок
     */
    private double evaluateSimpleExpression(String expression) throws Exception {
        // Разбиваем на токены с учётом знаков
        List<String> tokens = tokenize(expression);

        // Первый проход: возведение в степень (правоассоциативное)
        tokens = evaluatePower(tokens);

        // Второй проход: умножение, деление, целочисленное деление, остаток
        tokens = evaluateMD(tokens);

        // Третий проход: сложение и вычитание
        return evaluateAS(tokens);
    }

    /**
     * Разбиение выражения на токены
     */
    private List<String> tokenize(String expression) throws Exception {
        List<String> tokens = new ArrayList<>();
        StringBuilder currentNumber = new StringBuilder();

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                currentNumber.append(c);
            } else if (c == '÷') {
                // Обработка целочисленного деления (÷÷)
                if (i + 1 < expression.length() && expression.charAt(i + 1) == '÷') {
                    if (currentNumber.length() > 0) {
                        tokens.add(currentNumber.toString());
                        currentNumber = new StringBuilder();
                    }
                    tokens.add("÷÷");
                    i++; // Пропускаем второй символ
                } else {
                    throw new Exception("Неизвестный оператор: " + c);
                }
            } else if (c == '^') {
                if (currentNumber.length() > 0) {
                    tokens.add(currentNumber.toString());
                    currentNumber = new StringBuilder();
                }
                tokens.add("^");
            } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                if (currentNumber.length() > 0) {
                    tokens.add(currentNumber.toString());
                    currentNumber = new StringBuilder();
                }
                tokens.add(String.valueOf(c));
            } else if (c == '%') {
                if (currentNumber.length() > 0) {
                    tokens.add(currentNumber.toString());
                    currentNumber = new StringBuilder();
                }
                tokens.add("%");
            } else {
                throw new Exception("Недопустимый символ: " + c);
            }
        }

        if (currentNumber.length() > 0) {
            tokens.add(currentNumber.toString());
        }

        return tokens;
    }

    /**
     * Вычисление возведения в степень (правоассоциативное)
     */
    private List<String> evaluatePower(List<String> tokens) throws Exception {
        List<String> result = new ArrayList<>();

        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);

            if (token.equals("^")) {
                if (i == 0 || i == tokens.size() - 1) {
                    throw new Exception("Некорректное использование оператора ^");
                }

                // Получаем левый и правый операнды
                String leftToken = result.get(result.size() - 1);
                String rightToken = tokens.get(i + 1);

                double left = Double.parseDouble(leftToken);
                double right = Double.parseDouble(rightToken);
                double powerResult = Math.pow(left, right);

                // Заменяем последний элемент в результате
                result.remove(result.size() - 1);
                result.add(String.valueOf(powerResult));
                i++; // Пропускаем правый операнд
            } else {
                result.add(token);
            }
        }

        return result;
    }

    /**
     * Вычисление умножения, деления, целочисленного деления и остатка
     */
    private List<String> evaluateMD(List<String> tokens) throws Exception {
        List<String> result = new ArrayList<>();

        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);

            if (token.equals("*") || token.equals("/") || token.equals("÷÷") || token.equals("%")) {
                if (i == 0 || i == tokens.size() - 1) {
                    throw new Exception("Некорректное использование оператора " + token);
                }

                String leftToken = result.get(result.size() - 1);
                String rightToken = tokens.get(i + 1);

                double left = Double.parseDouble(leftToken);
                double right = Double.parseDouble(rightToken);
                double calcResult;

                switch (token) {
                    case "*":
                        calcResult = left * right;
                        break;
                    case "/":
                        if (right == 0) {
                            throw new Exception("Деление на ноль");
                        }
                        calcResult = left / right;
                        break;
                    case "÷÷":
                        if (right == 0) {
                            throw new Exception("Деление на ноль");
                        }
                        calcResult = (int) (left / right);
                        break;
                    case "%":
                        if (right == 0) {
                            throw new Exception("Деление на ноль");
                        }
                        calcResult = left % right;
                        break;
                    default:
                        throw new Exception("Неизвестный оператор");
                }

                result.remove(result.size() - 1);
                result.add(String.valueOf(calcResult));
                i++; // Пропускаем правый операнд
            } else {
                result.add(token);
            }
        }

        return result;
    }

    /**
     * Вычисление сложения и вычитания
     */
    private double evaluateAS(List<String> tokens) throws Exception {
        double result = Double.parseDouble(tokens.get(0));

        for (int i = 1; i < tokens.size(); i += 2) {
            String operator = tokens.get(i);
            double nextValue = Double.parseDouble(tokens.get(i + 1));

            switch (operator) {
                case "+":
                    result += nextValue;
                    break;
                case "-":
                    result -= nextValue;
                    break;
                default:
                    throw new Exception("Неизвестный оператор: " + operator);
            }
        }

        return result;
    }
}