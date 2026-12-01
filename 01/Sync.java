import java.util.*;

public class Sync {
    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }


    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();
    public static void main(String[] args) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Thread thread = new Thread(() -> {
                String route = generateRoute("RLRFR", 100);
                int rCount = route.length() - route.replace("R", "").length();
                synchronized (sizeToFreq) {
                    sizeToFreq.merge(rCount, 1, Integer::sum);
                }
            });
            thread.start();
            threads.add(thread);
        }
        for (Thread thread : threads) {
            thread.join();
        }

        Map.Entry<Integer, Integer> maxEntry = sizeToFreq.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .orElseThrow();

        System.out.printf("Самое частое количество повторений %d (встретилось %d раз)%n",
                maxEntry.getKey(), maxEntry.getValue());

        System.out.println("Другие размеры:");
        sizeToFreq.entrySet()
                .stream()
                .filter(entry -> !entry.getKey().equals(maxEntry.getKey())) // Пропускаем лидера
                // При желании можно отсортировать по убыванию частоты или по размеру:
                // .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .forEach(entry -> System.out.printf("- %d (%d раз)%n", entry.getKey(), entry.getValue()));
    }
}
