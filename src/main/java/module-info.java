module com.schedulersim {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens com.schedulersim.ui    to javafx.fxml;
    opens com.schedulersim.util  to javafx.base;
    opens com.schedulersim.model to javafx.base;

    exports com.schedulersim.ui;
    exports com.schedulersim.model;
    exports com.schedulersim.algorithm;
    exports com.schedulersim.util;
}
