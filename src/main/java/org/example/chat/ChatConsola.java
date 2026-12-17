package org.example.chat;

import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

/**
 * Bucle principal del chat por consola. No usa base de datos.
 * Para cambiar de Ollama a Groq basta con modificar la línea de PROVEEDOR.
 */
public class ChatConsola {

    // <-- Cambia solo esta línea: OLLAMA o GROQ
    private static final ModeloChatFactory.Proveedor PROVEEDOR = ModeloChatFactory.Proveedor.OLLAMA;

    public static void main(String[] args) {
        ChatModel modelo = ModeloChatFactory.crear(PROVEEDOR);

        System.out.println("Chat con " + PROVEEDOR + ". Escribe 'salir' para terminar.");

        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.print("Tú> ");
                if (!sc.hasNextLine()) {
                    break;
                }
                String entrada = sc.nextLine().trim();

                if (entrada.equalsIgnoreCase("salir")) {
                    break;
                }
                if (entrada.isEmpty()) {
                    continue;
                }

                try {
                    System.out.println("(pensando...)");
                    String respuesta = modelo.chat(entrada);
                    System.out.println("IA> " + respuesta);
                } catch (RuntimeException ex) {
                    System.out.println("Error al llamar al modelo: " + ex.getMessage());
                }
            }
        }

        System.out.println("Hasta luego.");
    }
}
