module cl.duoc.techfix.techfix {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.techfix.techfix to javafx.fxml;
    opens cl.duoc.techfix.techfix.model to javafx.base;

    exports cl.duoc.techfix.techfix;
    exports cl.duoc.techfix.techfix.model;
    exports cl.duoc.techfix.techfix.dao;
    exports cl.duoc.techfix.techfix.util;
}