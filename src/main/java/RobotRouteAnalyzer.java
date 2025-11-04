import java.util.*;
import java.util.concurrent.*;

public class RobotRouteAnalyzer {

    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(1000);
        List<Future<Integer>> futures = new ArrayList<>();

        for (int i = 0; i < 1000; i++) {
            Future<Integer> future = executor.submit(() -> {
                String route = generateRoute("RLRFR", 100);
                int rCount = 0;
                for (char c : route.toCharArray()) {
                    if (c == 'R') {
                        rCount++;
                    }
                }


                synchronized (sizeToFreq) {
                    sizeToFreq.put(rCount, sizeToFreq.getOrDefault(rCount, 0) + 1);
                }

                System.out.println("R count in route: " + rCount);
                return rCount;
            });
            futures.add(future);
        }


        for (Future<Integer> future : futures) {
            future.get();
        }

        executor.shutdown();


        printResults();
    }

    public static void printResults() {

        int maxFreq = -1;
        int maxCount = -1;
        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                maxFreq = entry.getKey();
            }
        }

        System.out.println("Самое частое количество повторений " + maxFreq + " (встретилось " + maxCount + " раз)");

        System.out.println("Другие размеры:");

        List<Map.Entry<Integer, Integer>> sortedEntries = new ArrayList<>(sizeToFreq.entrySet());
        int finalMaxFreq = maxFreq;
        sortedEntries.removeIf(entry -> entry.getKey() == finalMaxFreq);
        sortedEntries.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        for (Map.Entry<Integer, Integer> entry : sortedEntries) {
            System.out.println("- " + entry.getKey() + " (" + entry.getValue() + " раз)");
        }
    }
}