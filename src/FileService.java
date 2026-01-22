import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileService {
    private static final Logger log = LogManager.getLogger("fileservice");

    public String findLineWithMaxWords(Path file) throws IOException {
        log.info("Finding line with max words: {}", file);
        log.debug("Absolute file path: {}", file.toAbsolutePath());

        if (!Files.exists(file)) {
            log.warn("File not found: {}", file);
            throw new FileNotFoundException("Файл не знайдено: " + file);
        }

        String bestLine = null;
        int bestCount = -1;

        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                int words = countWords(line);
                if (words > bestCount) {
                    bestCount = words;
                    bestLine = line;
                }
            }
        }

        log.info("Max words count = {}", bestCount);
        log.debug("Best line = {}", bestLine);
        return bestLine;
    }

    public void encryptFile(Path input, Path output, char key) throws IOException {
        log.info("Encrypt: {} -> {}", input, output);
        log.debug("Key code = {}", (int) key);
        processCipher(input, output, key, true);
    }

    public void decryptFile(Path input, Path output, char key) throws IOException {
        log.info("Decrypt: {} -> {}", input, output);
        log.debug("Key code = {}", (int) key);
        processCipher(input, output, key, false);
    }

    private void processCipher(Path input, Path output, char key, boolean encrypt) throws IOException {
        if (!Files.exists(input)) {
            log.warn("Input not found: {}", input);
            throw new FileNotFoundException("Файл не знайдено: " + input);
        }

        Path parent = output.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);

        try (
                Reader baseReader = Files.newBufferedReader(input, StandardCharsets.UTF_8);
                Writer baseWriter = Files.newBufferedWriter(output, StandardCharsets.UTF_8)
        ) {
            if (encrypt) {

                try (ShiftCipherFilters.ShiftFilterWriter w =
                             new ShiftCipherFilters.ShiftFilterWriter(baseWriter, key)) {
                    copy(baseReader, w);
                }
            } else {
                try (ShiftCipherFilters.UnshiftFilterReader r =
                             new ShiftCipherFilters.UnshiftFilterReader(baseReader, key)) {
                    copy(r, baseWriter);
                }
            }
        } catch (IOException ex) {
            log.error("Cipher IO error", ex);
            throw ex;
        }

        log.debug("Cipher done. encrypt={}, output={}", encrypt, output);
    }

    private int countWords(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) return 0;
        return trimmed.split("\\s+").length;
    }

    private void copy(Reader r, Writer w) throws IOException {
        char[] buf = new char[4096];
        int n;
        while ((n = r.read(buf)) != -1) {
            w.write(buf, 0, n);
        }
    }
}
