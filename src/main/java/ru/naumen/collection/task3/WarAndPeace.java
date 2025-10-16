package ru.naumen.collection.task3;

import java.nio.file.Path;
import java.util.*;

/**
 * <p>Написать консольное приложение, которое принимает на вход произвольный текстовый файл в формате txt.
 * Нужно собрать все встречающийся слова и посчитать для каждого из них количество раз, сколько слово встретилось.
 * Морфологию не учитываем.</p>
 * <p>Вывести на экран наиболее используемые (TOP) 10 слов и наименее используемые (LAST) 10 слов</p>
 * <p>Проверить работу на романе Льва Толстого “Война и мир”</p>
 *
 * @author vpyzhyanov
 * @since 19.10.2023
 */
public class WarAndPeace
{
    private static final Map<String, Integer> map = new HashMap<>();

    private static List<String> keys;

    private static final Path WAR_AND_PEACE_FILE_PATH = Path.of("src/main/resources",
            "Лев_Толстой_Война_и_мир_Том_1,_2,_3,_4_(UTF-8).txt");

    /**
     * <ol>
     *     <li>
     *          Для решения данной задачи я использовал LinkedHashMap и две PriorityQueue
     *          <p><b>LinkedHashMap</b> позволяет эффективно получать и хранить информацию о том, сколько раз в тексте появлялось каждое слово.
     *          Также, эта структура данных хранит элементы в порядке добавления и обеспечивает более быструю итерацию по сравнению с HashMap.
     *          Это важно для данной задачи. В качестве ключей я сохранял сами слова, а в качестве значений - их количество появлений в тексте.
     *          <p><b>PriorityQueue</b> позволяет эффективно удалять наименьший или наибольший элемент.
     *          В задаче я использовал две PriorityQueue: pqMin для хранения редко встречающихся слов
     *          и pqMax для хранения часто встречающихся слов с их счётчиками.
     *          Также, я добавлял в обе PriorityQueue не более 10 элементов, чтобы обеспечить наименьшую сложность.
     *          <p><b>LinkedList</b> я использую для восстановления порядка в PriorityQueue. Это позволяет в дальнейшем вывести корректный ответ
     *          Эта структура данных обеспечивает более быстрое добавление элемента в начало списка (O(1)) по сравнению с ArrayList (O(n)),
     *          что важно для моего решения, хоть и работаю я с небольшим объёмом данных для вывода
     *      </li>
     *      <li>
     *          <p><b>Сложность алгоритма по времени:</b> O(n), где n - общее количество полученных слов
     *          <p><b>Сложность алгоритма по памяти:</b> O(m), где m - количество уникальных слов
     *      </li>
     *      <li>
     *          Перебор всех слов, добавление и обновление их счётчиков в LinkedHashMap имеет временную сложность O(n),
     *          где n - количество всех слов, полученных во время чтения файла.
     *          Перебор всех уникальных слов имеет временную сложность O(m), где m - количество уникальных слов.
     *          Добавление элемента в PriorityQueue имеет временную сложность O(log k), где k - количество элементов в этой коллекции
     *          В моём случае, k = 10, так как я добавляю в PriorityQueue не более 10 элементов (именно столько мне надо вывести в каждом случае).
     *          Получается, что временная сложность добавления элементов в PriorityQueue константная
     *          Перебор всех 10 элементов PriorityQueue, их удаление и помещение в список тоже имеет константную временную сложность.
     *          В итоге, сложность по времени составляет O(n)
     *          <p>Добавление уникальных слов и их счётчиков в LinkedHashMap имеет сложность по памяти O(m),
     *          где m - количество уникальных элементов.
     *          Добавление элементов в PriorityQueue имеет константную сложность, так как я добавляю не более 10 элементов
     *          Добавление элементов в список для корректного вывода тоже имеет константную сложность по памяти,
     *          так как вывести нужно только 10 слов (в обоих случаях)
     *          В итоге, сложность по памяти составляет O(m)
     *      </li>
     * </ol>
     */
    public static void main(String[] args) {
        Map<String, Integer> map = new LinkedHashMap<>();
        new WordParser(WAR_AND_PEACE_FILE_PATH)
                .forEachWord(word -> {
                    map.merge(word, 1, Integer::sum);
                });
        final int pqCapacity = 10;
        PriorityQueue<Map.Entry<String, Integer>> pqMax = new PriorityQueue<>(
                pqCapacity, (a, b) -> a.getValue().compareTo(b.getValue()));
        PriorityQueue<Map.Entry<String, Integer>> pqMin = new PriorityQueue<>(
                pqCapacity, (a, b) -> b.getValue().compareTo(a.getValue()));
        for (var entry : map.entrySet()) {
            if(pqMax.size() < pqCapacity){
                pqMax.add(entry);
            }
            if(pqMin.size() < pqCapacity){
                pqMin.add(entry);
            }

            int entryValue = entry.getValue();
            if(pqMax.size() >= pqCapacity && pqMax.peek().getValue() < entryValue){
                pqMax.poll();
                pqMax.add(entry);
            }
            if(pqMin.size() >= pqCapacity && pqMin.peek().getValue() > entryValue){
                pqMin.poll();
                pqMin.add(entry);
            }
        }
        List<Map.Entry<String, Integer>> list = getSortedList(pqMax);
        List<Map.Entry<String, Integer>> list2 = getSortedList(pqMin);
        printWordData(list, "TOP 10 наиболее используемых слов:");
        printWordData(list2, "LAST 10 наименее используемых:");
    }

    private static List<Map.Entry<String, Integer>> getSortedList(PriorityQueue<Map.Entry<String, Integer>> pq){
        List<Map.Entry<String, Integer>> result = new LinkedList<>();
        for(int i = 0; i < 10; i++){
            Map.Entry<String, Integer> currEntry = pq.poll();
            result.addFirst(currEntry);
        }
        return result;
    }

    private static void printWordData(List<Map.Entry<String, Integer>> list, String title){
        System.out.println(title);
        for(int i = 0; i < 10; i++){
            Map.Entry<String, Integer> currEntry = list.get(i);
            System.out.printf("%s - %d раз(а)\n", currEntry.getKey(), currEntry.getValue());
        }
    }
}
