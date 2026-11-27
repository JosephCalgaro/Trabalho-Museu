package me.implementacao.trabalhoimplementacao.conexao;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Conexao {


    private Properties carregarConfig() throws SQLException {
        Properties config = new Properties();

        Path arquivo = Path.of(".env");

        if (!Files.exists(arquivo)) {
            throw new SQLException("Arquivo .env não encontrado!");
        }

        try (Reader reader = Files.newBufferedReader(
                arquivo, StandardCharsets.UTF_8)) {

            config.load(reader);

        } catch (IOException e) {
            throw new SQLException(
                    "Erro ao carregar configurações do banco.", e);
        }

        return config;
    }
    public Connection getConexao() throws SQLException {
        Properties config = carregarConfig();

        return getConexao(config.getProperty("DB_NAME"), config);
    }

    public Connection getConexao(String banco) throws SQLException {
        Properties config = carregarConfig();

        return getConexao(banco, config);
    }

    private Connection getConexao(String banco, Properties config) throws SQLException {
        String host = config.getProperty("DB_HOST");
        String porta = config.getProperty("DB_PORT");
        String usuario = config.getProperty("DB_USER");
        String senha = config.getProperty("DB_PASSWORD");

        if (host == null || porta == null || usuario == null || senha == null || banco == null || banco.isBlank()) {

            throw new SQLException("Configurações do banco incompletas no .env!");
        }

        String url = "jdbc:mysql://" + host + ":" + porta + "/" + banco;
        return DriverManager.getConnection(url, usuario, senha);
    }

}
