import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Protocolo simples:
 *   Cliente envia: READ <numero-da-linha>
 *   Servidor responde: OK <conteudo-da-linha>
 *                  ou: ERR <mensagem>
 */
public final class ClientHandler implements Runnable {
    private final Socket socket;
    private final FileDataService service;

    public ClientHandler(Socket socket, FileDataService service) {
        this.socket = socket;
        this.service = service;
    }

    @Override
    public void run() {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {

            String request = in.readLine();
            String response = process(request);
            out.write(response);
            out.newLine();
            out.flush();
        } catch (IOException ignored) {
            // Em um exercício de benchmark, evitamos poluir a saída a cada conexão interrompida.
        }
    }

    private String process(String request) {
        if (request == null || request.isBlank()) {
            return "ERR Requisição vazia";
        }

        String[] parts = request.trim().split("\\s+");
        if (parts.length != 2 || !parts[0].equalsIgnoreCase("READ")) {
            return "ERR Use: READ <numero-da-linha>";
        }

        try {
            int lineNumber = Integer.parseInt(parts[1]);
            String line = service.readLineByNumber(lineNumber);
            return "OK " + line;
        } catch (NumberFormatException ex) {
            return "ERR Número de linha inválido";
        } catch (IllegalArgumentException | IOException ex) {
            return "ERR " + ex.getMessage();
        }
    }
}
