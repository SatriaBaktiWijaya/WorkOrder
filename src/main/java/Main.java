import api.AuthApiClient;
import api.WorkOrderApiRepository;
import controller.WorkOrderController;
import model.UserSession;
import view.LoginDialog;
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
            AuthApiClient authClient = new AuthApiClient(BACKEND_URL);
            LoginDialog loginDialog = new LoginDialog(null, authClient);
            UserSession session = loginDialog.showDialog();

            if (session == null) {
                System.exit(0);
                return;
            }

            WorkOrderApiRepository repository = new WorkOrderApiRepository(BACKEND_URL);
            repository.setUserRole(session.role());

            WorkOrderView view = new WorkOrderView();
            view.applyUserSession(session);
            new WorkOrderController(view, repository);
            view.setVisible(true);
        });
    }
}
