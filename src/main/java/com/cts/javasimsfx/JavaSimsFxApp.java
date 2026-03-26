package com.cts.javasimsfx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Logger;

public class JavaSimsFxApp extends Application {

    private static final Logger logger = Logger.getLogger(JavaSimsFxApp.class.getName());

    DatabaseConnection dc = new DatabaseConnection();
    private static Stage currentStg;

    @Override
    public void start(Stage primaryStage) throws IOException {
        currentStg = primaryStage;
        primaryStage.setResizable(true);
        FXMLLoader fxmlLoader = new FXMLLoader(JavaSimsFxApp.class.getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        primaryStage.setTitle("JavaSimsFx: User Login");
        primaryStage.setWidth(1100);
        primaryStage.setHeight(750);
        primaryStage.setScene(scene);
        primaryStage.show();

        try {
            dc.stat.executeUpdate("UPDATE tblUser SET userrole = 'School Superintendent' WHERE userrole = 'Manager'");
            dc.stat.executeUpdate("UPDATE tblUser SET userrole = 'School Supervisor' WHERE userrole = 'Supervisor'");
            dc.stat.executeUpdate("UPDATE tblUser SET userrole = 'Admin' WHERE userrole = 'Clerk'");
            dc.stat.executeUpdate("UPDATE tblstaff SET role = 'School Superintendent' WHERE role = 'Manager'");
            dc.stat.executeUpdate("UPDATE tblstaff SET role = 'School Supervisor' WHERE role = 'Supervisor'");
            dc.stat.executeUpdate("UPDATE tblstaff SET role = 'Admin' WHERE role = 'Clerk'");

            String query = "SELECT * FROM tblUser";
            dc.rst = dc.stat.executeQuery(query);

            while(dc.rst.next()) {
                System.out.print(dc.rst.getInt("userid"));
                System.out.print("  ");
                System.out.print(dc.rst.getString("username"));
                System.out.print("  ");
                System.out.print(dc.rst.getString("password"));
                System.out.print("  ");
                System.out.println(dc.rst.getString("userRole"));
            }
        } catch (SQLException e) {
            // Log the exception using the Java logger
            logger.severe("An error occurred: Database connectivity failed");
            logger.severe(e.toString());
            System.exit(0);
        }
    }

    public void changeScene(String fxml, Integer sWidth, Integer sHeight) throws IOException {
        Parent pane = FXMLLoader.load(getClass().getResource(fxml));

        switch (fxml) {
            case "dashboard-view.fxml":
                currentStg.setTitle("JavaSimsFx: Application Dashboard");
                break;

            case "application-dashboard-view.fxml":
                currentStg.setTitle("JavaSimsFx: Application Dashboard");
                break;

            case "register-user-view.fxml":
                currentStg.setTitle("JavaSimsFx: Register new User");
                break;
            case "inventory-accordion-view.fxml":
                currentStg.setTitle("JavaSimsFx: Customer Order Administration");
                break;
        }

        if (!currentStg.isMaximized()) {
            currentStg.setWidth(sWidth);
            currentStg.setHeight(sHeight);
        }
        currentStg.getScene().setRoot(pane);
    }

    public static void main(String[] args) {launch();}
}