package com.example.bookclientapp;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvResult;
    private List<Book> bookList = new ArrayList<>();
    private static final String FILE_NAME = "books.json";

    // URI провайдера из первого приложения
    private static final Uri CONTENT_URI = Uri.parse("content://com.example.bookproviderapp.provider/books");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvResult = findViewById(R.id.tvResult);
        Button btnGetBooks = findViewById(R.id.btnGetBooks);
        Button btnJsonToFile = findViewById(R.id.btnJsonToFile);
        Button btnReadFromFile = findViewById(R.id.btnReadFromFile);

        // 1. Получить данные через Content Provider
        btnGetBooks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getBooksFromProvider();
            }
        });

        // 2. Сохранить JSON в файл
        btnJsonToFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveJsonToFile();
            }
        });

        // 3. Прочитать JSON из файла
        btnReadFromFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                readJsonFromFile();
            }
        });
    }

    // Метод для получения данных через Content Provider
    private void getBooksFromProvider() {
        try {
            ContentResolver resolver = getContentResolver();
            Cursor cursor = resolver.query(CONTENT_URI, new String[]{"_id", "title", "author"}, null, null, "title ASC");

            if (cursor != null) {
                bookList.clear();
                int idColumn = cursor.getColumnIndex("_id");
                int titleColumn = cursor.getColumnIndex("title");
                int authorColumn = cursor.getColumnIndex("author");

                StringBuilder sb = new StringBuilder();
                sb.append("-Книги из провайдера-\n\n");

                while (cursor.moveToNext()) {
                    int id = cursor.getInt(idColumn);
                    String title = cursor.getString(titleColumn);
                    String author = cursor.getString(authorColumn);

                    bookList.add(new Book(id, title, author));

                    sb.append("ID: ").append(id).append("\n");
                    sb.append("Название: ").append(title).append("\n");
                    sb.append("Автор: ").append(author).append("\n");
                    sb.append("------------------------\n");
                }
                cursor.close();
                tvResult.setText(sb.toString());
                Toast.makeText(this, "Получено " + bookList.size() + " книг", Toast.LENGTH_SHORT).show();
            } else {
                tvResult.setText("Не удалось получить данные. Установите BookProviderApp сначала!");
                Toast.makeText(this, "Ошибка: провайдер не найден", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            tvResult.setText("Ошибка: " + e.getMessage());
            Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // Метод для сохранения JSON в файл
    private void saveJsonToFile() {
        if (bookList.isEmpty()) {
            Toast.makeText(this, "Сначала получите данные о книгах!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String jsonString = gson.toJson(bookList);

            File file = new File(getExternalFilesDir(null), FILE_NAME);
            FileWriter writer = new FileWriter(file);
            writer.write(jsonString);
            writer.close();

            tvResult.append("\n\nJSON сохранён в файл:\n" + file.getAbsolutePath() + "\n");
            tvResult.append("Содержимое JSON:\n" + jsonString);

            Toast.makeText(this, "JSON сохранён: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка сохранения: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Метод для чтения JSON из файла
    private void readJsonFromFile() {
        try {
            File file = new File(getExternalFilesDir(null), FILE_NAME);
            if (!file.exists()) {
                Toast.makeText(this, "Файл не найден! Сначала сохраните JSON", Toast.LENGTH_SHORT).show();
                return;
            }

            BufferedReader reader = new BufferedReader(new FileReader(file));
            StringBuilder jsonContent = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonContent.append(line);
            }
            reader.close();

            // Парсим JSON обратно в список книг
            Gson gson = new Gson();
            Type bookListType = new TypeToken<List<Book>>(){}.getType();
            List<Book> booksFromJson = gson.fromJson(jsonContent.toString(), bookListType);

            StringBuilder sb = new StringBuilder();
            sb.append("\n\n-Данные из JSON файла-\n\n");
            for (Book book : booksFromJson) {
                sb.append("ID: ").append(book.getId()).append("\n");
                sb.append("Название: ").append(book.getTitle()).append("\n");
                sb.append("Автор: ").append(book.getAuthor()).append("\n");
                sb.append("------------------------\n");
            }
            tvResult.append(sb.toString());
            Toast.makeText(this, "Прочитано " + booksFromJson.size() + " книг из JSON", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка чтения: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}