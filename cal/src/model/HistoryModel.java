package model;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class HistoryModel {
    private List<HistoryEntry> history;
    private String currentFilePath;
    private static final String DEFAULT_DIR = "history";
    private static final String DEFAULT_FILE_NAME = "log.log";

    public HistoryModel() {
        history = new ArrayList<>();
        // Создание директории для истории, если её нет
        try {
            Files.createDirectories(Paths.get(DEFAULT_DIR));
        } catch (IOException e) {
            System.err.println("Не удалось создать директорию для истории: " + e.getMessage());
        }
        currentFilePath = Paths.get(DEFAULT_DIR, DEFAULT_FILE_NAME).toString();
        loadHistoryFromFile();
    }

    /**
     * Добавление новой записи в историю
     */
    public void addEntry(HistoryEntry entry) {
        history.add(entry);
        saveHistoryToFile(currentFilePath);
    }

    /**
     * Получение всей истории
     */
    public List<HistoryEntry> getHistory() {
        return new ArrayList<>(history);
    }

    /**
     * Очистка истории
     */
    public void clearHistory() {
        history.clear();
        saveHistoryToFile(currentFilePath);
    }

    /**
     * Сохранение выбранных записей в файл
     * @param entries выбранные записи
     * @param filePath путь к файлу
     * @return сообщение о результате
     */
    public String saveSelectedEntries(List<HistoryEntry> entries, String filePath) {
        String resolvedPath = resolveFilePath(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(resolvedPath))) {
            writer.write("=== Выбранные уравнения и результаты ===\n");
            writer.write("Сохранено: " + java.time.LocalDateTime.now() + "\n\n");
            for (HistoryEntry entry : entries) {
                writer.write(entry.toFileString() + "\n");
            }
            return "Сохранено в: " + new File(resolvedPath).getAbsolutePath();
        } catch (IOException e) {
            return "Ошибка сохранения: " + e.getMessage();
        }
    }

    /**
     * Сохранение всей истории в файл
     * @param filePath путь к файлу
     * @return сообщение о результате
     */
    public String saveAllHistory(String filePath) {
        String resolvedPath = resolveFilePath(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(resolvedPath))) {
            writer.write("=== История всех вычислений ===\n");
            writer.write("Сохранено: " + java.time.LocalDateTime.now() + "\n\n");
            for (HistoryEntry entry : history) {
                writer.write(entry.toFileString() + "\n");
            }
            return "Сохранено в: " + new File(resolvedPath).getAbsolutePath();
        } catch (IOException e) {
            return "Ошибка сохранения: " + e.getMessage();
        }
    }

    /**
     * Загрузка истории из файла
     */
    private void loadHistoryFromFile() {
        File file = new File(currentFilePath);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains(" = ")) {
                    String[] parts = line.split(" = ");
                    if (parts.length == 2) {
                        try {
                            String expression = parts[0];
                            double result = Double.parseDouble(parts[1]);
                            history.add(new HistoryEntry(expression, result));
                        } catch (NumberFormatException e) {
                            // Пропускаем некорректные строки
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Не удалось загрузить историю: " + e.getMessage());
        }
    }

    /**
     * Сохранение истории в файл
     */
    private void saveHistoryToFile(String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (HistoryEntry entry : history) {
                writer.write(entry.toFileString() + "\n");
            }
        } catch (IOException e) {
            System.err.println("Не удалось сохранить историю: " + e.getMessage());
        }
    }

    /**
     * Обработка пути к файлу согласно требованиям:
     * - Если путь не указан -> используется текущий файл истории
     * - Если указано только имя файла с расширением -> сохраняется в папке программы
     * - Если указан только путь -> создаётся файл log.log по этому пути
     * - Если указан полный путь с именем -> сохраняется по указанному пути
     */
    private String resolveFilePath(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return currentFilePath;
        }

        String input = userInput.trim();
        Path path = Paths.get(input);

        // Проверка, является ли введённая строка абсолютным путём
        if (path.isAbsolute()) {
            // Если указан полный путь с именем файла
            if (input.matches(".*\\.[a-zA-Z0-9]+$")) {
                return input;
            } else {
                // Только путь, без имени файла
                return Paths.get(input, DEFAULT_FILE_NAME).toString();
            }
        } else {
            // Относительный путь или только имя файла
            if (input.matches(".*\\.[a-zA-Z0-9]+$")) {
                // Только имя файла с расширением
                return Paths.get(System.getProperty("user.dir"), input).toString();
            } else {
                // Путь без имени файла
                return Paths.get(input, DEFAULT_FILE_NAME).toString();
            }
        }
    }

    /**
     * Получение текущего пути к файлу истории
     */
    public String getCurrentFilePath() {
        return currentFilePath;
    }
}