import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;

/**
 * Cliente de benchmark para medir vazão em requisições por segundo.
 *
 * Uso:
 *   java -cp out br.ufg.concorrente.BenchmarkClient <host> <porta> <concorrencia> <duracao-seg> <max-linha>
 *
 * Exemplo:
 *   java -cp out br.ufg.concorrente.BenchmarkClient 127.0.0.1 9003 64 10 10000
 */
public final class BenchmarkClient {
    private static final int CONNECT_TIMEOUT_MS = 1_000;
    private static final int READ_TIMEOUT_MS = 2_000;

    public static void main(String[] args) throws InterruptedException {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 9001;
        int concurrency = args.length > 2 ? Integer.parseInt(args[2]) : 32;
        int durationSeconds = args.length > 3 ? Integer.parseInt(args[3]) : 10;
        int maxLine = args.length > 4 ? Integer.parseInt(args[4]) : 10_000;

        LongAdder success = new LongAdder();
        LongAdder errors = new LongAdder();
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(concurrency);
        List<Thread> workers = new ArrayList<>();

        long deadline = System.nanoTime() + durationSeconds * 1_000_000_000L;

        for (int i = 0; i < concurrency; i++) {
            Thread worker = new Thread(() -> {
                try {
                    startGate.await();
                    while (System.nanoTime() < deadline) {
                        int lineNumber = ThreadLocalRandom.current().nextInt(1, maxLine + 1);
                        if (sendRequest(host, port, lineNumber)) {
                            success.increment();
                        } else {
                            errors.increment();
                        }
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
            worker.setName("bench-worker-" + i);
            workers.add(worker);
            worker.start();
        }

        long startedAt = System.nanoTime();
        startGate.countDown();
        doneGate.await();
        long endedAt = System.nanoTime();

        double elapsedSeconds = (endedAt - startedAt) / 1_000_000_000.0;
        long ok = success.sum();
        long fail = errors.sum();
        double rps = ok / elapsedSeconds;

        System.out.printf("porta=%d concorrencia=%d duracao=%.2fs sucesso=%d erros=%d vazao=%.2f req/s%n",
                port, concurrency, elapsedSeconds, ok, fail, rps);
    }

    private static boolean sendRequest(String host, int port, int lineNumber) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            socket.setSoTimeout(READ_TIMEOUT_MS);

            try (BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

                out.write("READ " + lineNumber);
                out.newLine();
                out.flush();

                String response = in.readLine();
                return response != null && response.startsWith("OK ");
            }
        } catch (IOException ex) {
            return false;
        }
    }
}
