package controller;

import model.CalculatorModel;
import model.HistoryEntry;
import model.HistoryModel;
import view.CalculatorView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class CalculatorController {
    private CalculatorModel model;
    private HistoryModel historyModel;
    private CalculatorView view;

    public CalculatorController(CalculatorModel model, HistoryModel historyModel, CalculatorView view) {
        this.model = model;
        this.historyModel = historyModel;
        this.view = view;

        // Регистрация слушателей
        this.view.addCalculateListener(new CalculateListener());
        this.view.addClearListener(new ClearListener());
        this.view.addExitListener(new ExitListener());
        this.view.addSaveAllListener(new SaveAllListener());
        this.view.addSaveSelectedListener(new SaveSelectedListener());
        this.view.addRefreshHistoryListener(new RefreshHistoryListener());

        // Загрузка истории при запуске
        refreshHistoryDisplay();
    }

    class CalculateListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String expression = view.getExpression();
            if (expression.isEmpty()) {
                view.showError("Введите выражение для вычисления!");
                return;
            }

            try {
                double result = model.calculate(expression);
                String resultText = String.format("%s = %.10f", expression, result);
                view.setResult(resultText);

                // Сохранение в историю
                HistoryEntry entry = new HistoryEntry(expression, result);
                historyModel.addEntry(entry);
                refreshHistoryDisplay();

            } catch (Exception ex) {
                view.showError("Ошибка вычисления: " + ex.getMessage());
            }
        }
    }

    class ClearListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            view.clearExpression();
            view.setResult("Введите выражение и нажмите 'Вычислить'");
        }
    }

    class ExitListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int confirm = JOptionPane.showConfirmDialog(view,
                    "Вы уверены, что хотите выйти?", "Выход",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        }
    }

    class SaveAllListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String filePath = view.getSaveFilePath();
            String result = historyModel.saveAllHistory(filePath);
            view.showInfo(result);
        }
    }

    class SaveSelectedListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            List<String> selectedItems = view.getSelectedEntries();
            if (selectedItems.isEmpty()) {
                view.showError("Не выбрано ни одного уравнения для сохранения!");
                return;
            }

            // Получение выбранных записей из истории
            List<HistoryEntry> allHistory = historyModel.getHistory();
            List<HistoryEntry> selectedEntries = new ArrayList<>();

            for (String selected : selectedItems) {
                // Парсинг строки вида "N. выражение = результат"
                int dotIndex = selected.indexOf('.');
                if (dotIndex != -1) {
                    String rest = selected.substring(dotIndex + 1).trim();
                    int eqIndex = rest.indexOf(" = ");
                    if (eqIndex != -1) {
                        String expr = rest.substring(0, eqIndex);
                        // Поиск записи в истории
                        for (HistoryEntry entry : allHistory) {
                            if (entry.getExpression().equals(expr)) {
                                selectedEntries.add(entry);
                                break;
                            }
                        }
                    }
                }
            }

            if (selectedEntries.isEmpty()) {
                view.showError("Не удалось найти выбранные записи!");
                return;
            }

            String filePath = view.getSaveFilePath();
            String result = historyModel.saveSelectedEntries(selectedEntries, filePath);
            view.showInfo(result);
        }
    }

    class RefreshHistoryListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            refreshHistoryDisplay();
            view.showInfo("История обновлена. Текущий файл: " + historyModel.getCurrentFilePath());
        }
    }

    private void refreshHistoryDisplay() {
        List<HistoryEntry> history = historyModel.getHistory();
        view.updateHistoryDisplay(history);
    }
}