import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;

/**
 * Versão 2: servidor multi-threaded com uma nova thread por requisição.
 *
 * A thread principal aceita conexões e cria uma nova Thread para cada cliente.
 */
public final class ThreadPerRequestFileServer {
    private static final int BACKLOG = 1024;

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9002;
        Path filePath = args.length > 1 ? Path.of(args[1]) : Path.of("data.txt");

        FileDataService service = new FileDataService(filePath);
        try (ServerSocket serverSocket = new ServerSocket(port, BACKLOG)) {
            System.out.printf("ThreadPerRequestFileServer ouvindo na porta %d e lendo %s%n", port, filePath);

            while (true) {
                Socket socket = serverSocket.accept();
                Thread worker = new Thread(new ClientHandler(socket, service));
                worker.start();
            }
        }
    }
}
