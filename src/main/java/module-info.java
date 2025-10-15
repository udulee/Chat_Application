module lk.ijse.chat_application {
    requires javafx.controls;
    requires javafx.fxml;


    opens lk.ijse.chat_application to javafx.fxml;
    exports lk.ijse.chat_application;
}