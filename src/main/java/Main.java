import api.WorkOrderApiRepository;
import controller.WorkOrderController;
import repository.IWorkOrderRepository;
import view.WorkOrderView;

import javax.swing.*;

public class Main {

    private static final String BACKEND_URL = "http://localhost:8080";

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            IWorkOrderRepository repository = new WorkOrderApiRepository(BACKEND_URL);
            WorkOrderView view = new WorkOrderView();
            new WorkOrderController(view, repository);
            view.setVisible(true);
        });
    }
}
