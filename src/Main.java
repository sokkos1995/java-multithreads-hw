import java.util.*;
import java.util.concurrent.*;

public class Main {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        String[] texts = new String[25];
        for (int i = 0; i < texts.length; i++) {
            texts[i] = generateText("aab", 30_000);
        }

        long startTs = System.currentTimeMillis(); // start time
        
        // Создаем пул потоков (количество потоков = количеству процессоров)
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        
        // Список для хранения Future объектов
        List<Future<Integer>> futures = new ArrayList<>();
        
        // Отправляем задачи в пул потоков
        for (String text : texts) {
            Callable<Integer> task = () -> {
                int maxSize = 0;
                for (int i = 0; i < text.length(); i++) {
                    for (int j = 0; j < text.length(); j++) {
                        if (i >= j) {
                            continue;
                        }
                        boolean bFound = false;
                        for (int k = i; k < j; k++) {
                            if (text.charAt(k) == 'b') {
                                bFound = true;
                                break;
                            }
                        }
                        if (!bFound && maxSize < j - i) {
                            maxSize = j - i;
                        }
                    }
                }
                System.out.println(text.substring(0, 100) + " -> " + maxSize);
                return maxSize;
            };
            
            futures.add(executor.submit(task)); // отправляем задачу и сохраняем Future
        }
        
        // Находим максимальный интервал среди всех строк
        int globalMaxSize = 0;
        for (Future<Integer> future : futures) {
            int currentMaxSize = future.get(); // ожидаем и получаем результат
            if (currentMaxSize > globalMaxSize) {
                globalMaxSize = currentMaxSize;
            }
        }
        
        // Завершаем работу пула потоков
        executor.shutdown();
        
        long endTs = System.currentTimeMillis(); // end time
        System.out.println("Максимальный интервал среди всех строк: " + globalMaxSize);
        System.out.println("Time: " + (endTs - startTs) + "ms");
    }
    
    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }
}