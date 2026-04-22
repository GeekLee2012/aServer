package xyz.rive.aserver;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import xyz.rive.aserver.control.StageDnmAction;

import java.io.IOException;

public class MainApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 323, 157);
        stage.initStyle(StageStyle.TRANSPARENT);
        scene.setFill(null);
        stage.setTitle("aServer");
        stage.setScene(scene);
        stage.setUserData(new StageDnmAction(stage, scene.getRoot()));
        stage.setOnCloseRequest(event -> ApplicationContext.getInstance().exit());
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}