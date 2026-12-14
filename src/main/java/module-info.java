module cl.duoc.techfix.techfix {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.techfix.techfix to javafx.fxml;
    exports cl.duoc.techfix.techfix;
}