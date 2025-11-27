package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.List;

public class Main extends Application {

    // Lab3: parameters that come from the command line
    private static int MaxAtmpt;   // n
    private static int BlockTime;  // t

    @Override
    public void start(Stage primaryStage) throws Exception {

        // Read n and t from program arguments (if given)
        List<String> args = getParameters().getRaw();

        if (args.size() == 2) {
            // Lab3 behaviour: get values from command line
            try {
                MaxAtmpt = Integer.parseInt(args.get(0));   // n
                BlockTime = Integer.parseInt(args.get(1));  // t
            } catch (NumberFormatException e) {
                System.out.println("Invalid parameters. Using default n=3, t=15.");
                MaxAtmpt = 3;
                BlockTime = 15;
            }
        } else {
            // No (or wrong number of) parameters → use default values
            System.out.println("No parameters given. Using default n=3, t=15.");
            MaxAtmpt = 3;      // maximal number of failed attempts
            BlockTime = 15;    // blocking time in seconds
        }

        // Load FXML and pass n,t to the controller
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Rayan.fxml"));
        Parent root = loader.load();

        LoginController controller = loader.getController();
        controller.SetLimit(MaxAtmpt, BlockTime);

        primaryStage.setTitle("Login");
        primaryStage.setScene(new Scene(root));
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
