import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Versão 3: servidor multi-threaded com pool fixo de threads.
 *
 * A thread principal aceita conexões e entrega cada requisição para o pool.
 * O desenho segue o sketch de NetworkService + Handler apresentado no slide 35.
 */
public final class ThreadPoolFileServer {
    private static final int BACKLOG = 1024;

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9003;
        Path filePath = args.length > 1 ? Path.of(args[1]) : Path.of("data.txt");
        int poolSize = args.length > 2 ? Integer.parseInt(args[2]) : Runtime.getRuntime().availableProcessors();

        FileDataService service = new FileDataService(filePath);
        ExecutorService pool = Executors.newFixedThreadPool(poolSize);

        try (ServerSocket serverSocket = new ServerSocket(port, BACKLOG)) {
            System.out.printf("ThreadPoolFileServer ouvindo na porta %d, pool=%d, lendo %s%n", port, poolSize, filePath);

            while (true) {
                Socket socket = serverSocket.accept();
                pool.execute(new ClientHandler(socket, service));
            }
        } finally {
            pool.shutdown();
        }
    }
}
