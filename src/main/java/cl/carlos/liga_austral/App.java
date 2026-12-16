package cl.carlos.liga_austral;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/registro-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource("view/styles.css").toExternalForm());
        stage.setTitle("Liga Austral E-Sports — Registro de competidores");
        stage.setScene(scene);
        stage.show();
    }
}
