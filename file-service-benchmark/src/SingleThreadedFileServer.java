import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;

/**
 * Versão 1: servidor single-threaded.
 *
 * A thread principal aceita uma conexão e atende a requisição completamente
 * antes de aceitar a próxima conexão.
 */
public final class SingleThreadedFileServer {
    private static final int BACKLOG = 1024;

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9001;
        Path filePath = args.length > 1 ? Path.of(args[1]) : Path.of("data.txt");

        FileDataService service = new FileDataService(filePath);
        try (ServerSocket serverSocket = new ServerSocket(port, BACKLOG)) {
            System.out.printf("SingleThreadedFileServer ouvindo na porta %d e lendo %s%n", port, filePath);

            while (true) {
                Socket socket = serverSocket.accept();
                new ClientHandler(socket, service).run();
            }
        }
    }
}
