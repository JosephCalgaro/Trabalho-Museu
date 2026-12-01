module me.implementacao.trabalhoimplementacao {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;
    requires bcrypt;
    requires java.desktop;

    opens me.implementacao.trabalhoimplementacao to javafx.fxml;
    opens me.implementacao.trabalhoimplementacao.controller to javafx.fxml;
    opens me.implementacao.trabalhoimplementacao.model to javafx.fxml;


    exports me.implementacao.trabalhoimplementacao;
}
