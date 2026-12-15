module Liga.Austral.E.Sports {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires mysql.connector.j;
    requires java.sql;

    exports cl.carlos.liga_austral to javafx.graphics;
    opens cl.carlos.liga_austral.controller to javafx.fxml;
}