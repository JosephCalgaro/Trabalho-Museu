module me.implementacao.trabalhoimplementacao {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens me.implementacao.trabalhoimplementacao to javafx.fxml;
    exports me.implementacao.trabalhoimplementacao;
}