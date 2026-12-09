
package ecocity.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        Label titre = new Label("Win Nparki ?");
        Label message = new Label("JavaFX fonctionne !");

        VBox contenu = new VBox(20);

        contenu.getChildren().add(titre);
        contenu.getChildren().add(message);

        Scene scene = new Scene(contenu, 430, 760);

        stage.setTitle("ECOCITY");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
