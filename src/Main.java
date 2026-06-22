import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal que lanza la aplicación JavaFX.
 * Asegúrate de que el módulo JavaFX esté configurado en el classpath/modulepath.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Carga el archivo FXML de la vista principal
        Parent root = FXMLLoader.load(getClass().getResource("/vista/paciente.fxml"));

        Scene scene = new Scene(root, 1050, 720);

        primaryStage.setTitle("Sistema de Registro de Pacientes – Clínica Digital");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
