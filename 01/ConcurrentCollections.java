import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class ConcurrentCollections {
    public static final int QUEUE_SIZE = 100;
    public static final int TEXTS = 10_000;
    public static final int TEXT_SIZE = 100_000;

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    public static int exactLetterCount(String text, char letter) {
        int countLetter = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == letter) {
                countLetter++;
            }
        }
        return countLetter;
    }

    public static Thread startConsumer(BlockingQueue<String> queue, char letter) {
        Thread consumer = new Thread(() -> {
            int maxCount = 0;
            String maxElement = "";
            for (int i = 0; i < TEXTS; i++) {
                try {
                    String element = queue.take();
                    int currentCount = exactLetterCount(element, letter);
                    if (currentCount > maxCount) {
                        maxCount = currentCount;
                        maxElement = element;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            }
            System.out.println("Count of '" + letter + "': " + maxCount + "; Max element: " + maxElement.substring(0, 50) + "...");
        });
        consumer.start();
        return consumer;
    }

    public static ArrayBlockingQueue<String> queueA = new ArrayBlockingQueue<>(QUEUE_SIZE);
    public static ArrayBlockingQueue<String> queueB = new ArrayBlockingQueue<>(QUEUE_SIZE);
    public static ArrayBlockingQueue<String> queueC = new ArrayBlockingQueue<>(QUEUE_SIZE);

    public static void main(String[] args) throws InterruptedException {
        Thread producer = new Thread(() -> {
            for (int i = 0; i < TEXTS; i++) {
                try {
                    String text = generateText("abc", TEXT_SIZE);
                    queueA.put(text);
                    queueB.put(text);
                    queueC.put(text);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        producer.start();

        List<Thread> consumers = new ArrayList<>();
        consumers.add(startConsumer(queueA, 'a'));
        consumers.add(startConsumer(queueB, 'b'));
        consumers.add(startConsumer(queueC, 'c'));

        for (Thread consumer : consumers) {
            consumer.join();
        }
    }
}
