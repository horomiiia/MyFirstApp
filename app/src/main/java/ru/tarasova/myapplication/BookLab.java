package ru.tarasova.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Environment;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import ru.tarasova.myapplication.database.BookBaseHelper;
import ru.tarasova.myapplication.database.BookCursorWrapper;
import ru.tarasova.myapplication.database.BookDbSchema;

public class BookLab {
    private static final String TAG = "BookLab";
    private static BookLab sBookLab;
    private Context mContext;
    private SQLiteDatabase mDatabase;

    public static BookLab get(Context context) {
        if (sBookLab == null) {
            sBookLab = new BookLab(context);
        }
        return sBookLab;
    }

    private BookLab(Context context) {
        mContext = context.getApplicationContext();
        mDatabase = new BookBaseHelper(mContext).getWritableDatabase();
        Log.d(TAG, "База данных открыта");
    }

    public void addBook(Book book) {
        if (book == null || book.getId() == null) {
            Log.e(TAG, "❌ Нельзя добавить null книгу");
            return;
        }

        // Проверяем, нет ли уже такой книги
        Book existing = getBook(book.getId());
        if (existing != null) {
            Log.d(TAG, "📝 Книга уже существует, обновляем вместо добавления");
            updateBook(book);
            return;
        }

        ContentValues values = getContentValues(book);
        long rowId = mDatabase.insert(BookDbSchema.BookTable.NAME, null, values);

        if (rowId == -1) {
            Log.e(TAG, "❌ ОШИБКА: Не удалось добавить книгу! UUID: " + book.getId());
        } else {
            Log.d(TAG, "✅ Книга ДОБАВЛЕНА. Row ID: " + rowId + ", Название: " + book.getTitle());
        }
    }

    public File getPhotoFile(Book book) {
        File externalFilesDir = mContext.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (externalFilesDir == null) {
            return null;
        }
        return new File(externalFilesDir, book.getPhotoFilename());
    }

    public void updateBook(Book book) {
        if (book == null || book.getId() == null) {
            Log.e(TAG, "❌ Нельзя обновить null книгу");
            return;
        }

        String uuidString = book.getId().toString();

        // ПРОВЕРЯЕМ, СУЩЕСТВУЕТ ЛИ КНИГА
        Book existingBook = getBook(book.getId());

        if (existingBook == null) {
            // Книги нет - это ошибка, не добавляем автоматически!
            Log.e(TAG, "❌ НЕЛЬЗЯ ОБНОВИТЬ: Книга с UUID " + uuidString + " не существует в БД!");
            Log.e(TAG, "   Нужно использовать addBook() для новых книг");
            return;  // ← ВАЖНО: НЕ вызываем addBook() автоматически!
        }

        // Книга существует - обновляем
        ContentValues values = getContentValues(book);
        int rowsUpdated = mDatabase.update(BookDbSchema.BookTable.NAME, values,
                BookDbSchema.BookTable.Cols.UUID + " = ?",
                new String[]{uuidString});

        if (rowsUpdated == 0) {
            Log.e(TAG, "❌ ОШИБКА: Книга не обновилась! UUID: " + uuidString);
        } else {
            Log.d(TAG, "✅ Книга ОБНОВЛЕНА: " + book.getTitle() + " (UUID: " + uuidString + ")");
        }
    }

    public void deleteBook(Book book) {
        if (book == null || book.getId() == null) {
            Log.e(TAG, "❌ Нельзя удалить null книгу");
            return;
        }

        String uuidString = book.getId().toString();

        // ПРОВЕРЯЕМ, СУЩЕСТВУЕТ ЛИ КНИГА
        Book existingBook = getBook(book.getId());
        if (existingBook == null) {
            Log.d(TAG, "📖 Книга с UUID " + uuidString + " не найдена в БД");
            return;
        }

        int rowsDeleted = mDatabase.delete(BookDbSchema.BookTable.NAME,
                BookDbSchema.BookTable.Cols.UUID + " = ?",
                new String[]{uuidString});

        if (rowsDeleted > 0) {
            Log.d(TAG, "🗑️ Книга УДАЛЕНА: " + existingBook.getTitle() + " (UUID: " + uuidString + ")");
        } else {
            Log.e(TAG, "❌ ОШИБКА: Не удалось удалить книгу!");
        }
    }

    public List<Book> getBooks() {
        List<Book> books = new ArrayList<>();
        BookCursorWrapper cursor = queryBooks(null, null);
        try {
            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                Book book = cursor.getBook();
                books.add(book);
                Log.d(TAG, "📖 Загружена книга: " + book.getTitle() + " (UUID: " + book.getId() + ")");
                cursor.moveToNext();
            }
        } finally {
            cursor.close();
        }
        Log.d(TAG, "📚 Всего книг в БД: " + books.size());
        return books;
    }

    public Book getBook(UUID id) {
        if (id == null) {
            Log.e(TAG, "❌ Нельзя найти книгу с null UUID");
            return null;
        }

        BookCursorWrapper cursor = queryBooks(
                BookDbSchema.BookTable.Cols.UUID + " = ?",
                new String[]{id.toString()}
        );
        try {
            if (cursor.getCount() == 0) {
                Log.d(TAG, "🔍 Книга с UUID " + id + " НЕ НАЙДЕНА");
                return null;
            }
            cursor.moveToFirst();
            Book book = cursor.getBook();
            Log.d(TAG, "🔍 Книга НАЙДЕНА: " + book.getTitle() + " (UUID: " + id + ")");
            return book;
        } finally {
            cursor.close();
        }
    }

    private BookCursorWrapper queryBooks(String whereClause, String[] whereArgs) {
        Cursor cursor = mDatabase.query(
                BookDbSchema.BookTable.NAME,
                null,
                whereClause,
                whereArgs,
                null,
                null,
                null
        );
        return new BookCursorWrapper(cursor);
    }

    private static ContentValues getContentValues(Book book) {
        ContentValues values = new ContentValues();
        values.put(BookDbSchema.BookTable.Cols.UUID, book.getId().toString());
        values.put(BookDbSchema.BookTable.Cols.TITLE, book.getTitle());
        values.put(BookDbSchema.BookTable.Cols.DATE, book.getDate().getTime());
        values.put(BookDbSchema.BookTable.Cols.READED, book.isReaded() ? 1 : 0);
        return values;
    }
}