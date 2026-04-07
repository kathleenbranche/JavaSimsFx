module com.cts.javasimsfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires javafx.swing;
    requires javafx.media;
    requires java.sql;
    requires kernel;
    requires layout;
    requires io;

    opens com.cts.javasimsfx to javafx.fxml;
    exports com.cts.javasimsfx;
}
