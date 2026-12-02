import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class Concurrent {
    public static final AtomicInteger counter3letter = new AtomicInteger(0);
    public static final AtomicInteger counter4letter = new AtomicInteger(0);
    public static final AtomicInteger counter5letter = new AtomicInteger(0);

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    public static boolean isAppropriate(String text) {
        return isPalindrome(text) || isAscending(text);
    }

    private static boolean isPalindrome(String text) {
        return text.contentEquals(new StringBuilder(text).reverse());
    }

    private static boolean isAscending(String text) {
        for (int i = 1; i < text.length(); i++) {
            if (text.charAt(i) < text.charAt(i - 1)) {
                return false;
            }
        }
        return true;
    }


    public static void main(String[] args) throws InterruptedException {
        Random random = new Random();
        String[] texts = new String[100_000];
        for (int i = 0; i < texts.length; i++) {
            texts[i] = generateText("abc", 3 + random.nextInt(3));
        }
        ArrayList<Thread> threads = new ArrayList<>();

        Thread thread1 = new Thread(() -> {
            for (String text : texts) {
                if (text.length() == 3 && isAppropriate(text)) {
                    counter3letter.incrementAndGet();
                }
            }
        });
        threads.add(thread1);
        thread1.start();
        Thread thread2 = new Thread(() -> {
            for (String text : texts) {
                if (text.length() == 4 && isAppropriate(text)) {
                    counter4letter.incrementAndGet();
                }
            }
        });
        threads.add(thread2);
        thread2.start();
        Thread thread3 = new Thread(() -> {
            for (String text : texts) {
                if (text.length() == 5 && isAppropriate(text)) {
                    counter5letter.incrementAndGet();
                }
            }
        });
        threads.add(thread3);
        thread3.start();

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("Красивых слов с длиной 3: " + counter3letter.get() + " шт.");
        System.out.println("Красивых слов с длиной 4: " + counter4letter.get() + " шт.");
        System.out.println("Красивых слов с длиной 5: " + counter5letter.get() + " шт.");
    }
}
