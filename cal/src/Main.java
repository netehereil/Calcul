import controller.CalculatorController;
import model.CalculatorModel;
import model.HistoryModel;
import view.CalculatorView;

public class Main {
    public static void main(String[] args) {
        // Инициализация компонентов MVC
        CalculatorModel model = new CalculatorModel();
        HistoryModel historyModel = new HistoryModel();
        CalculatorView view = new CalculatorView();

        // Создание контроллера и связывание компонентов
        new CalculatorController(model, historyModel, view);

        // Запуск приложения
        view.setVisible(true);
    }
}