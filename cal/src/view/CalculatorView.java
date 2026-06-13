package view;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;
import model.HistoryEntry;

public class CalculatorView extends JFrame {

    // Компоненты ввода
    private JTextField expressionField;
    private JButton calculateButton;
    private JButton clearButton;
    private JButton exitButton;

    // Компоненты отображения результата
    private JLabel resultLabel;

    // Компоненты для работы с файлами
    private JTextField saveFilePathField;
    private JButton saveAllButton;
    private JButton saveSelectedButton;
    private JButton refreshHistoryButton;
    private JList<String> selectionList;
    private DefaultListModel<String> selectionListModel;

    public CalculatorView() {
        initUI();
    }

    private void initUI() {
        setTitle("Калькулятор MVC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Основная панель с BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Верхняя панель (ввод)
        mainPanel.add(createInputPanel(), BorderLayout.NORTH);

        // Центральная панель (история и результат)
        mainPanel.add(createCenterPanel(), BorderLayout.CENTER);

        // Нижняя панель (сохранение)
        mainPanel.add(createSavePanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new TitledBorder("Ввод выражения"));

        expressionField = new JTextField();
        calculateButton = new JButton("Вычислить (=)");
        clearButton = new JButton("Очистить");
        exitButton = new JButton("Выход");

        // Добавляем подсказку для пользователя
        expressionField.setToolTipText("Поддерживаемые операции: + - * / ** // % ( )");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        panel.add(expressionField, BorderLayout.CENTER);
        panel.add(calculateButton, BorderLayout.EAST);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));

        // Панель результата
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(new TitledBorder("Результат"));
        resultLabel = new JLabel("Введите выражение и нажмите 'Вычислить'", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        resultLabel.setForeground(Color.BLUE);
        resultPanel.add(resultLabel, BorderLayout.CENTER);

        // Панель истории с возможностью выбора
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(new TitledBorder("История (выберите уравнения для сохранения)"));

        selectionListModel = new DefaultListModel<>();
        selectionList = new JList<>(selectionListModel);
        selectionList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        JScrollPane scrollPane = new JScrollPane(selectionList);
        refreshHistoryButton = new JButton("Обновить историю");

        historyPanel.add(scrollPane, BorderLayout.CENTER);
        historyPanel.add(refreshHistoryButton, BorderLayout.SOUTH);

        panel.add(resultPanel);
        panel.add(historyPanel);

        return panel;
    }

    private JPanel createSavePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new TitledBorder("Сохранение в файл"));

        JPanel pathPanel = new JPanel(new BorderLayout(5, 5));
        JLabel pathLabel = new JLabel("Путь/имя файла:");
        saveFilePathField = new JTextField();
        saveFilePathField.setToolTipText("Примеры: log.txt, /home/user/results, C:\\Users\\results.md, D:\\logs\\");
        pathPanel.add(pathLabel, BorderLayout.WEST);
        pathPanel.add(saveFilePathField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        saveAllButton = new JButton("Сохранить всю историю");
        saveSelectedButton = new JButton("Сохранить выбранные уравнения");

        buttonPanel.add(saveAllButton);
        buttonPanel.add(saveSelectedButton);

        panel.add(pathPanel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);

        return panel;
    }

    // Геттеры для контроллера
    public String getExpression() {
        return expressionField.getText().trim();
    }

    public void setResult(String result) {
        resultLabel.setText(result);
    }

    public void clearExpression() {
        expressionField.setText("");
        expressionField.requestFocus(); // Устанавливаем фокус обратно на поле ввода
    }

    public void updateHistoryDisplay(List<HistoryEntry> history) {
        selectionListModel.clear();
        for (int i = 0; i < history.size(); i++) {
            HistoryEntry entry = history.get(i);
            // Форматируем вывод, обрезая слишком длинные выражения
            String expr = entry.getExpression();
            if (expr.length() > 50) {
                expr = expr.substring(0, 47) + "...";
            }
            selectionListModel.addElement(String.format("%d. %s = %.10f",
                    i + 1, expr, entry.getResult()));
        }
    }

    public List<String> getSelectedEntries() {
        return selectionList.getSelectedValuesList();
    }

    public String getSaveFilePath() {
        String path = saveFilePathField.getText().trim();
        return path.isEmpty() ? null : path;
    }

    public void showMessage(String message, String title, boolean isError) {
        if (isError) {
            JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void showError(String message) {
        showMessage(message, "Ошибка", true);
    }

    public void showInfo(String message) {
        showMessage(message, "Информация", false);
    }

    // Добавление слушателей
    public void addCalculateListener(java.awt.event.ActionListener listener) {
        calculateButton.addActionListener(listener);
        // Добавляем возможность вычисления по нажатию Enter
        expressionField.addActionListener(listener);
    }

    public void addClearListener(java.awt.event.ActionListener listener) {
        clearButton.addActionListener(listener);
    }

    public void addExitListener(java.awt.event.ActionListener listener) {
        exitButton.addActionListener(listener);
    }

    public void addSaveAllListener(java.awt.event.ActionListener listener) {
        saveAllButton.addActionListener(listener);
    }

    public void addSaveSelectedListener(java.awt.event.ActionListener listener) {
        saveSelectedButton.addActionListener(listener);
    }

    public void addRefreshHistoryListener(java.awt.event.ActionListener listener) {
        refreshHistoryButton.addActionListener(listener);
    }

  private JMenuBar menuBar;
    private JMenu themeMenu;
    
    // Цветовые схемы
    private ColorScheme currentScheme;
    
    // Определяем цветовые схемы
    private static class ColorScheme {
        String name;
        Color background;
        Color panelBg;
        Color buttonBg;
        Color buttonFg;
        Color resultFg;
        Color historyBg;
        Color historyFg;
        Color borderColor;
        
        ColorScheme(String name, Color background, Color panelBg, Color buttonBg, 
                    Color buttonFg, Color resultFg, Color historyBg, Color historyFg, Color borderColor) {
            this.name = name;
            this.background = background;
            this.panelBg = panelBg;
            this.buttonBg = buttonBg;
            this.buttonFg = buttonFg;
            this.resultFg = resultFg;
            this.historyBg = historyBg;
            this.historyFg = historyFg;
            this.borderColor = borderColor;
        }
    }
    
    public CalculatorView() {
        initUI();
    }
    
    private void initUI() {
        setTitle("Калькулятор MVC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        // Создание меню
        createMenuBar();
        
        // Основная панель с BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Верхняя панель (ввод)
        mainPanel.add(createInputPanel(), BorderLayout.NORTH);
        
        // Центральная панель (история и результат)
        mainPanel.add(createCenterPanel(), BorderLayout.CENTER);
        
        // Нижняя панель (сохранение)
        mainPanel.add(createSavePanel(), BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Установка темы по умолчанию
        setTheme("Светлая");
    }
    
    private void createMenuBar() {
        menuBar = new JMenuBar();
        themeMenu = new JMenu("Темы");
        
        // Создание пунктов меню для разных тем
        String[] themes = {"Светлая", "Тёмная", "Голубая", "Зелёная", "Фиолетовая"};
        for (String theme : themes) {
            JMenuItem menuItem = new JMenuItem(theme);
            menuItem.addActionListener(e -> setTheme(theme));
            themeMenu.add(menuItem);
        }
        
        menuBar.add(themeMenu);
        setJMenuBar(menuBar);
    }
    
    private void setTheme(String themeName) {
        ColorScheme scheme = getColorScheme(themeName);
        if (scheme == null) return;
        
        currentScheme = scheme;
        
        // Установка фона основного окна
        getContentPane().setBackground(scheme.background);
        
        // Обновление цветов всех компонентов
        updateComponentColors(getContentPane(), scheme);
        
        // Перерисовка
        SwingUtilities.updateComponentTreeUI(this);
    }
    
    private ColorScheme getColorScheme(String themeName) {
        switch (themeName) {
            case "Светлая":
                return new ColorScheme(
                    "Светлая",
                    new Color(245, 245, 245),  // background
                    new Color(255, 255, 255),  // panelBg
                    new Color(70, 130, 200),   // buttonBg
                    Color.WHITE,               // buttonFg
                    new Color(0, 100, 0),      // resultFg
                    new Color(250, 250, 250),  // historyBg
                    Color.BLACK,               // historyFg
                    Color.GRAY                 // borderColor
                );
                
            case "Тёмная":
                return new ColorScheme(
                    "Тёмная",
                    new Color(43, 43, 43),     // background
                    new Color(60, 60, 60),     // panelBg
                    new Color(100, 100, 100),  // buttonBg
                    Color.WHITE,               // buttonFg
                    new Color(100, 200, 100),  // resultFg
                    new Color(50, 50, 50),     // historyBg
                    Color.WHITE,               // historyFg
                    Color.DARK_GRAY            // borderColor
                );
                
            case "Голубая":
                return new ColorScheme(
                    "Голубая",
                    new Color(173, 216, 230),  // LightBlue
                    new Color(135, 206, 235),  // SkyBlue
                    new Color(0, 105, 148),    // SteelBlue
                    Color.WHITE,
                    new Color(0, 0, 139),      // DarkBlue
                    new Color(224, 255, 255),  // LightCyan
                    Color.BLACK,
                    new Color(70, 130, 180)    // Border
                );
                
            case "Зелёная":
                return new ColorScheme(
                    "Зелёная",
                    new Color(144, 238, 144),  // LightGreen
                    new Color(152, 251, 152),  // PaleGreen
                    new Color(34, 139, 34),    // ForestGreen
                    Color.WHITE,
                    new Color(0, 100, 0),      // DarkGreen
                    new Color(240, 255, 240),  // HoneyDew
                    Color.BLACK,
                    new Color(60, 179, 113)    // MediumSeaGreen
                );
                
            case "Фиолетовая":
                return new ColorScheme(
                    "Фиолетовая",
                    new Color(216, 191, 216),  // Thistle
                    new Color(221, 160, 221),  // Plum
                    new Color(106, 90, 205),   // SlateBlue
                    Color.WHITE,
                    new Color(75, 0, 130),     // Indigo
                    new Color(245, 245, 245),  // WhiteSmoke
                    Color.BLACK,
                    new Color(123, 104, 238)   // MediumSlateBlue
                );
                
            default:
                return null;
        }
    }
    
    private void updateComponentColors(Container container, ColorScheme scheme) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JPanel) {
                comp.setBackground(scheme.panelBg);
                updateComponentColors((Container) comp, scheme);
            } else if (comp instanceof JButton) {
                comp.setBackground(scheme.buttonBg);
                comp.setForeground(scheme.buttonFg);
                ((JButton) comp).setOpaque(true);
                ((JButton) comp).setBorderPainted(false);
            } else if (comp instanceof JLabel) {
                if (comp == resultLabel) {
                    comp.setForeground(scheme.resultFg);
                } else {
                    comp.setForeground(scheme.historyFg);
                }
            } else if (comp instanceof JTextField) {
                comp.setBackground(scheme.historyBg);
                comp.setForeground(scheme.historyFg);
            } else if (comp instanceof JList) {
                comp.setBackground(scheme.historyBg);
                comp.setForeground(scheme.historyFg);
            } else if (comp instanceof JScrollPane) {
                comp.setBackground(scheme.historyBg);
                updateComponentColors((Container) comp, scheme);
            } else if (comp instanceof JMenuBar) {
                comp.setBackground(scheme.panelBg);
                comp.setForeground(scheme.historyFg);
            } else if (comp instanceof JMenu) {
                comp.setBackground(scheme.panelBg);
                comp.setForeground(scheme.historyFg);
            } else if (comp instanceof JMenuItem) {
                comp.setBackground(scheme.panelBg);
                comp.setForeground(scheme.historyFg);
            }
        }
    }

}