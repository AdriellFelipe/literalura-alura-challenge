package br.com.alura.literalura.config;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import org.slf4j.LoggerFactory;
import java.util.Scanner;

public class LoginConfig {

    // Criando o logger
    private static final Logger logger = (Logger) LoggerFactory.getLogger(LoginConfig.class);

    public static void main(String[] args) {
        // Definindo nível de log (pode ser DEBUG, INFO, WARN, ERROR)
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        logger.setLevel(Level.DEBUG);

        Scanner scanner = new Scanner(System.in);

        // Login fake (apenas exemplo)
        String usuarioCorreto = "admin";
        String senhaCorreta = "1234";

        logger.info("Aplicação de login iniciada...");

        System.out.print("Digite o usuário: ");
        String usuario = scanner.nextLine();

        System.out.print("Digite a senha: ");
        String senha = scanner.nextLine();

        if (usuario.equals(usuarioCorreto) && senha.equals(senhaCorreta)) {
            logger.info("Usuário '{}' logado com sucesso!", usuario);
            System.out.println("Login realizado com sucesso!");
        } else {
            logger.warn("Tentativa de login falhou para usuário '{}'", usuario);
            System.out.println("Usuário ou senha incorretos.");
        }

        logger.info("Aplicação finalizada.");
    }
}

