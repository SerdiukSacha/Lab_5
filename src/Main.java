import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Logger log = LogManager.getLogger("main");
    public static void main(String[] args) {
        log.info("Program started");

        Scanner sc = new Scanner(System.in);
        FileService fs = new FileService();

        while (true) {
            printMenu();

            System.out.print(I18n.t("prompt.choice"));
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print(I18n.t("prompt.path"));
                        Path p = Path.of(sc.nextLine().trim());

                        log.debug("Option 1, file={}", p);
                        String line = fs.findLineWithMaxWords(p);

                        System.out.println();
                        System.out.println(I18n.t("result.maxWordsLine"));
                        System.out.println(line == null ? I18n.t("result.emptyFile") : line);
                    }
                    case "2" -> {
                        System.out.print(I18n.t("prompt.inputFile"));
                        Path in = Path.of(sc.nextLine().trim());
                        System.out.print(I18n.t("prompt.outputFile"));
                        Path out = Path.of(sc.nextLine().trim());
                        System.out.print(I18n.t("prompt.keyChar"));
                        char key = readSingleChar(sc);

                        log.debug("Option 2, in={}, out={}, key={}", in, out, (int) key);
                        fs.encryptFile(in, out, key);
                        System.out.println(I18n.t("result.encrypted"));
                    }
                    case "3" -> {
                        System.out.print(I18n.t("prompt.inputFile"));
                        Path in = Path.of(sc.nextLine().trim());
                        System.out.print(I18n.t("prompt.outputFile"));
                        Path out = Path.of(sc.nextLine().trim());
                        System.out.print(I18n.t("prompt.keyChar"));
                        char key = readSingleChar(sc);

                        log.debug("Option 3, in={}, out={}, key={}", in, out, (int) key);
                        fs.decryptFile(in, out, key);
                        System.out.println(I18n.t("result.decrypted"));
                    }
                    case "4" -> {
                        System.out.print(I18n.t("prompt.url"));
                        String url = sc.nextLine().trim();

                        log.debug("Option 4, url={}", url);
                        Map<String, Integer> freq = TagCounter.countTags(url);

                        System.out.println();
                        System.out.println(I18n.t("tags.lex"));
                        TagCounter.printLexicographic(freq);

                        System.out.println();
                        System.out.println(I18n.t("tags.freq"));
                        TagCounter.printByFrequency(freq);
                    }
                    case "5" -> chooseLanguage(sc);
                    case "0" -> {
                        log.info("Program finished by user");
                        System.out.println(I18n.t("bye"));
                        return;
                    }
                    default -> System.out.println(I18n.t("error.badMenu"));
                }
            } catch (Exception ex) {
                log.error("Unhandled error: {}", ex.getMessage(), ex);
                System.out.println(I18n.t("error.generic") + ex.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println(I18n.t("menu.header"));
        System.out.println("1) " + I18n.t("menu.item1"));
        System.out.println("2) " + I18n.t("menu.item2"));
        System.out.println("3) " + I18n.t("menu.item3"));
        System.out.println("4) " + I18n.t("menu.item4"));
        System.out.println("5) " + I18n.t("menu.lang"));
        System.out.println("0) " + I18n.t("menu.exit"));
        System.out.println();
    }

    private static void chooseLanguage(Scanner sc) {
        System.out.println();
        System.out.println(I18n.t("lang.choose"));
        System.out.println("1) Українська");
        System.out.println("2) English");
        System.out.print(I18n.t("prompt.choice"));

        String c = sc.nextLine().trim();
        if ("1".equals(c)) {
            I18n.setLocale(new Locale("uk"));
        } else if ("2".equals(c)) {
            I18n.setLocale(Locale.ENGLISH);
        } else {
            System.out.println(I18n.t("error.badMenu"));
            return;
        }

        log.info("Language changed to {}", I18n.getLocale());
        System.out.println(I18n.t("lang.changed"));
    }

    private static char readSingleChar(Scanner sc) {
        while (true) {
            String s = sc.nextLine();
            if (s != null && s.length() == 1) return s.charAt(0);
            System.out.print(I18n.t("error.needOneChar"));
        }
    }
}
