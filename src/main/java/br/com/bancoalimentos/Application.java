package br.com.bancoalimentos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada do MVP do Banco de Alimentos.
 *
 * <p>O sistema apoia bancos de alimentos comunitarios no controle de doacoes
 * recebidas, saldo de estoque e distribuicao para familias atendidas,
 * contribuindo com o ODS 2 - Fome Zero e Agricultura Sustentavel.</p>
 */
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
