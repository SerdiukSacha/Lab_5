import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileService {

    public String findLineWithMaxWords(Path file) throws IOException {
        if (!Files.exists(file)) throw new FileNotFoundException("Файл не знайдено: " + file);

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
        return bestLine;
    }

    private int countWords(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) return 0;
        return trimmed.split("\\s+").length;
    }

    public void encryptFile(Path input, Path output, char key) throws IOException {
        processCipher(input, output, key, true);
    }

    public void decryptFile(Path input, Path output, char key) throws IOException {
        processCipher(input, output, key, false);
    }

    private void processCipher(Path input, Path output, char key, boolean encrypt) throws IOException {
        if (!Files.exists(input)) throw new FileNotFoundException("Файл не знайдено: " + input);

        Files.createDirectories(output.toAbsolutePath().getParent() == null
                ? Path.of(".")
                : output.toAbsolutePath().getParent());

        try (
                Reader baseReader = Files.newBufferedReader(input, StandardCharsets.UTF_8);
                Writer baseWriter = Files.newBufferedWriter(output, StandardCharsets.UTF_8)
        ) {
            if (encrypt) {
                try (ShiftCipherFilters.ShiftFilterReader r = new ShiftCipherFilters.ShiftFilterReader(baseReader, key);
                     ShiftCipherFilters.ShiftFilterWriter w = new ShiftCipherFilters.ShiftFilterWriter(baseWriter, key)) {
                    copyWithWriterShift(baseReader, w);
                }
            } else {
                try (ShiftCipherFilters.UnshiftFilterReader r = new ShiftCipherFilters.UnshiftFilterReader(baseReader, key);
                     Writer w = baseWriter) {
                    copy(r, w);
                }
            }
        }
    }

    private void copyWithWriterShift(Reader r, Writer shiftedWriter) throws IOException {
        char[] buf = new char[4096];
        int n;
        while ((n = r.read(buf)) != -1) {
            shiftedWriter.write(buf, 0, n);
        }
    }

    private void copy(Reader r, Writer w) throws IOException {
        char[] buf = new char[4096];
        int n;
        while ((n = r.read(buf)) != -1) {
            w.write(buf, 0, n);
        }
    }
}
