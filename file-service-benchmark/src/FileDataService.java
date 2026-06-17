import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * Serviço de leitura do arquivo no servidor.
 *
 * Thread safety:
 * - A classe não mantém estado mutável compartilhado além do Path, que é imutável.
 * - Cada chamada de readLineByNumber abre seu próprio Stream do arquivo e usa apenas
 *   variáveis locais, confinadas à thread que atende a requisição.
 * - O arquivo é apenas lido, não modificado pelo servidor.
 */
public final class FileDataService {
    private final Path filePath;

    public FileDataService(Path filePath) {
        this.filePath = filePath;
    }

    public String readLineByNumber(int lineNumber) throws IOException {
        if (lineNumber <= 0) {
            throw new IllegalArgumentException("O número da linha deve ser maior que zero.");
        }

        try (Stream<String> lines = Files.lines(filePath, StandardCharsets.UTF_8)) {
            return lines
                    .skip(lineNumber - 1L)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Linha não encontrada: " + lineNumber));
        }
    }
}
