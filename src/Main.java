import java.nio.file.Path;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        FileService fs = new FileService();

        while (true) {
            System.out.println("""
                    
                    ===== MENU =====
                    1) Знайти рядок з максимальною кількістю слів у файлі
                    2) Зашифрувати файл (зсув на код ключового символу)
                    3) Дешифрувати файл
                    4) Порахувати частоту HTML-тегів за URL (вивід 2 способами)
                    0) Вихід
                    """);

            System.out.print("Ваш вибір: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Введіть шлях до файлу: ");
                        Path p = Path.of(sc.nextLine().trim());
                        String line = fs.findLineWithMaxWords(p);
                        System.out.println("\nРядок з максимальною кількістю слів:");
                        System.out.println(line == null ? "(файл порожній)" : line);
                    }
                    case "2" -> {
                        System.out.print("Вхідний файл: ");
                        Path in = Path.of(sc.nextLine().trim());
                        System.out.print("Вихідний файл: ");
                        Path out = Path.of(sc.nextLine().trim());
                        System.out.print("Ключовий символ (1 символ): ");
                        char key = readSingleChar(sc);

                        fs.encryptFile(in, out, key);
                        System.out.println("Готово: файл зашифровано.");
                    }
                    case "3" -> {
                        System.out.print("Вхідний файл: ");
                        Path in = Path.of(sc.nextLine().trim());
                        System.out.print("Вихідний файл: ");
                        Path out = Path.of(sc.nextLine().trim());
                        System.out.print("Ключовий символ (1 символ): ");
                        char key = readSingleChar(sc);

                        fs.decryptFile(in, out, key);
                        System.out.println("Готово: файл дешифровано.");
                    }
                    case "4" -> {
                        System.out.print("Введіть URL сторінки: ");
                        String url = sc.nextLine().trim();

                        Map<String, Integer> freq = TagCounter.countTags(url);

                        System.out.println("\n--- (a) Лексикографічно за тегом ---");
                        TagCounter.printLexicographic(freq);

                        System.out.println("\n--- (b) За зростанням частоти ---");
                        TagCounter.printByFrequency(freq);
                    }
                    case "0" -> {
                        System.out.println("Вихід.");
                        return;
                    }
                    default -> System.out.println("Невірний пункт меню.");
                }
            } catch (Exception ex) {
                System.out.println("Помилка: " + ex.getMessage());
            }
        }
    }

    private static char readSingleChar(Scanner sc) {
        while (true) {
            String s = sc.nextLine();
            if (s != null && s.length() == 1) return s.charAt(0);
            System.out.print("Потрібно ввести рівно 1 символ. Спробуйте ще раз: ");
        }
    }
}
