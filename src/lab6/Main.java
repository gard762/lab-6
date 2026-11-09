package lab6;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args){
        List<Visitor> visitors = loadVisitors("books.json");

        if (visitors == null || visitors.isEmpty()) {
            System.out.println("Не удалось загрузить данные или файл пуст.");
            return;
        }

        System.out.println("=== Задание №1. Посетители библиотеки ===");
        task1(visitors);

        System.out.println("\n=== Задание №2. Книги без повторений ===");
        task2(visitors);

        System.out.println("\n=== Задание №3. Сортировка книг ===");
        task3(visitors);

        System.out.println("\n=== Задание №4. Поиск автора ===");
        task4(visitors);

        System.out.println("\n=== Задание №5. Максимальное число книг ===");
        task5(visitors);

        System.out.println("\n=== Задание №6. Сообщения подписчикам ===");
        task6(visitors);
    }

    public static List<Visitor> loadVisitors(String filePath){
        try (Reader reader = new FileReader(filePath)){
            Gson gson = new Gson();
            Type listType = new TypeToken<List<Visitor>>() {}.getType();
            return gson.fromJson(reader, listType);
        } catch (IOException e){
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public static void task1(List<Visitor> visitors){
        System.out.println("Список посетителей:");
        visitors.forEach(v -> System.out.println(v.getName() + " " + v.getSurname()));

        long count = visitors.stream().count();
        System.out.println("Количество посетителей: " + count);
    }

    public static void task2(List<Visitor> visitors){
        List<Book> uniqeBooks = visitors.stream()
                .filter(v -> v.getFavoriteBooks() != null)
                .flatMap(v -> v.getFavoriteBooks().stream())
                .distinct()
                .collect(Collectors.toList());
        System.out.println("Список книг:");
        uniqeBooks.forEach(b -> System.out.println(b.getName() + " (" + b.getAuthor() + ")"));
        long count = uniqeBooks.stream().count();
        System.out.println("Количество уникальных книг: " + count);
    }

    public static void task3(List<Visitor> visitors){
        List<Book> sortedBooks = visitors.stream()
                .filter(b -> b.getFavoriteBooks() != null)
                .flatMap(b -> b.getFavoriteBooks().stream())
                .sorted(Comparator.comparingInt(Book::getPublishingYear))
                .collect(Collectors.toList());
        System.out.println("Книги, по году издания:");
        sortedBooks.forEach(b -> System.out.println(b.getPublishingYear() + " " + b.getName()));
    }

    public static void task4(List<Visitor> visitors){
        boolean hasAusten = visitors.stream()
                .filter(b -> b.getFavoriteBooks() != null)
                .flatMap(b -> b.getFavoriteBooks().stream())
                .anyMatch(b -> b.getAuthor().equals("Jane Austen"));
        if(hasAusten){
            System.out.println("У кого-то из посетителей есть книга Jane Austen");
        } else{
            System.out.println("Книг Jane Austen у посетителей нет");
        }
    }

    public static void task5(List<Visitor> visitors){
        int maxBooks = visitors.stream()
                .filter(v -> v.getFavoriteBooks() != null)
                .mapToInt(v -> v.getFavoriteBooks().size())
                .max()
                .orElse(0);
        System.out.println("Максимальное количество книг у одного посетителя: " + maxBooks);
    }

    public static void task6(List<Visitor> visitors){
        double avgBooks = visitors.stream()
                .filter(v -> v.getFavoriteBooks() != null)
                .mapToInt(v -> v.getFavoriteBooks().size())
                .average()
                .orElse(0.0);
        System.out.println("Среднее количество книг у посетителя: " + avgBooks);
        List<SmsMessage> messages = visitors.stream()
                .filter(Visitor::isSubscribed)
                .filter(v -> v.getFavoriteBooks() != null)
                .map(v -> {
                    int count = v.getFavoriteBooks().size();
                    String text;
                    if (count > avgBooks){
                        text = "you are bookworm";
                    } else if (count < avgBooks){
                        text = "read more";
                    } else {
                        text = "fine";
                    }
                    return new SmsMessage(v.getPhone(), text);
                })
                .collect(Collectors.toList());
        System.out.println("Сгенерированные SMS: ");
        messages.forEach(m -> System.out.println("На номер: " + m.getPhoneNumber() + ": " + m.getMessage()));
    }
}