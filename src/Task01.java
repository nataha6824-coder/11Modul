import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Task01 {

    // Максимальное число, до которого проверяем числа
    private static final int MAX = 999999;

    // Размер одного блока чисел для каждого потока
    private static final int CHUNK_SIZE = 1000;

    // Количество одновременно работающих потоков
    private static final int THREAD_COUNT = 3;

    // Атомарный счётчик для безопасного распределения чисел между потоками
    // AtomicInteger гарантирует, что потоки не получат одинаковые блоки
    private static final AtomicInteger nextNumber = new AtomicInteger(1);

    // Потокобезопасная очередь для хранения найденных счастливых чисел
    // Несколько потоков могут добавлять числа одновременно
    private static final ConcurrentLinkedQueue<Integer> results =
            new ConcurrentLinkedQueue<>();

    // Класс рабочего потока
    static class LuckyThread extends Thread {

        // Метод run() содержит код, который выполняет каждый поток
        @Override
        public void run() {

            // Поток продолжает работу, пока не закончатся числа
            while (true) {

                // Получаем начало нового блока и сразу резервируем следующие 1000 чисел
                // getAndAdd выполняет получение и увеличение атомарно
                int start = nextNumber.getAndAdd(CHUNK_SIZE);

                // Если начало блока больше максимального числа, завершаем поток
                if (start > MAX) {
                    break;
                }

                // Определяем конец блока, не выходя за предел MAX
                int end = Math.min(start + CHUNK_SIZE - 1, MAX);

                // Проверяем каждое число из полученного блока
                for (int x = start; x <= end; x++) {

                    // Вычисляем сумму первых трёх цифр шестизначного числа
                    int leftSum =
                            (x / 1000) % 10
                                    + (x / 10000) % 10
                                    + (x / 100000) % 10;

                    // Вычисляем сумму последних трёх цифр числа
                    int rightSum =
                            x % 10
                                    + (x / 10) % 10
                                    + (x / 100) % 10;

                    // Если суммы равны, число является счастливым
                    if (leftSum == rightSum) {

                        // Добавляем найденное число в общую потокобезопасную очередь
                        results.add(x);
                    }
                }
            }
        }
    }

    // Главный метод программы, с которого начинается выполнение
    public static void main(String[] args) throws InterruptedException {

        // Создаём массив для хранения трёх потоков
        Thread[] threads = new Thread[THREAD_COUNT];

        // Создаём и запускаем все три потока
        for (int i = 0; i < THREAD_COUNT; i++) {

            // Создаём новый объект рабочего потока
            threads[i] = new LuckyThread();

            // Запускаем поток, чтобы он выполнялся параллельно с остальными
            threads[i].start();
        }

        // Ждём завершения каждого рабочего потока
        // join() не позволяет главному потоку продолжить работу раньше времени
        for (Thread thread : threads) {
            thread.join();
        }

        // Переносим все найденные числа из очереди в обычный список
        List<Integer> sortedResults = new ArrayList<>(results);

        // Сортируем числа, так как потоки могли найти их в разном порядке
        Collections.sort(sortedResults);

        // Выводим все найденные счастливые числа
        for (int number : sortedResults) {
            System.out.println(number);
        }

        // Выводим общее количество найденных чисел
        System.out.println("Total: " + sortedResults.size());
    }
}