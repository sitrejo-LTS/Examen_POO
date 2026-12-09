module dev.xrhozt.examen_poo {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires java.sql;
    requires com.oracle.database.jdbc;

    opens dev.xrhozt.examen_poo.controller to javafx.fxml;
    exports dev.xrhozt.examen_poo;
}