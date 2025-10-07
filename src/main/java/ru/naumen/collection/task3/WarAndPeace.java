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
     *         Для решения этой задачи я использовал две структуры данных - HashMap и ArrayList
     *         <p>HashMap позволяет эффективно получать и хранить информацию о том, сколько раз в тексте появлялось каждое слово.
     *         В качестве ключей я сохранял сами слова, а в качестве значений - их количество появлений в тексте
     *         <p>ArrayList с помощью метода sort() позволяет отсортировать слова по их количеству появлений в тексте.
     *         В него я кладу ключи из HashMap, то есть сами слова. А сортирую по значениям, которые я получаю из HashMap
     *      </li>
     *      <li>
     *          <p><b>Сложность алгоритма по времени:</b> O(m * log(m) + n), где m - количество уникальных слов,
     *          а n - общее количество полученных слов
     *          <p><b>Сложность алгоритма по памяти:</b> O(2 * m), где m - количество уникальных слов
     *      </li>
     *      <li>
     *          Перебор всех слов, добавление и обновление их счётчиков в HashMap имеет временную сложность O(n),
     *          где n - количество всех слов, полученных во время чтения файла
     *          Добавление ключей HashMap, то есть неповторяющихся слов, в ArrayList имеет сложность O(m),
     *          где m - количество уникальных слов
     *          Сортировка неповторяющихся слов в ArrayList с помощью метода sort() имеет сложность O(m * log(m))
     *          в обычном случае, поскольку в этом методе используется Merge sort или Tim sort в зависимости от ситуации.
     *          Получение элемента HashMap по ключу и элемента ArrayList по индексу имеет сложность O(1).
     *          Соответственно, получение десяти таких элементов будет иметь сложность O(10)
     *          В итоге, временная сложность составляет O(m * log(m) + n)
     *          <p> Добавление уникальных слов в HashMap с количествами их появлений в тексте
     *          имеет сложность по памяти O(m), где m - количество неповторяющихся слов
     *          Добавление тех же слов в ArrayList имеет такую же сложность по памяти: O(m)
     *          В итоге, сложность алгоритма по памяти составляет O(2 * m)
     *      </li>
     * </ol>
     */
    public static void main(String[] args) {
        var wordsLimit = 10;
        new WordParser(WAR_AND_PEACE_FILE_PATH)
                .forEachWord(word ->
                    map.put(word, map.getOrDefault(word, 0) + 1)
                );
        keys = new ArrayList<>(map.keySet());
        keys.sort(Comparator.comparingInt(map::get));

        System.out.println("TOP 10 наиболее используемых слов:");
        for(int i = keys.size() - 1; i >= keys.size() - wordsLimit; i--){
            printWordData(i);
        }

        System.out.println("\nLAST 10 наименее используемых:");
        for(int i = 0; i < wordsLimit; i++){
            printWordData(i);
        }
    }

    public static void printWordData(int i){
        var word = keys.get(i);
        var count = map.get(word);
        System.out.printf("%s - %d раз(а)\n", word, count);
    }
}
