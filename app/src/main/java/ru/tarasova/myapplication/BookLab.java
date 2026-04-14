package ru.tarasova.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import database.BookBaseHelper;
import database.BookCursorWrapper;
import database.BookDbSchema;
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
        ContentValues values = getContentValues(book);
        long rowId = mDatabase.insert(BookDbSchema.BookTable.NAME, null, values);

        if (rowId == -1) {
            Log.e(TAG, " ОШИБКА: Не удалось добавить книгу в БД! UUID: " + book.getId());
        } else {
            Log.d(TAG, " Книга добавлена в БД. Row ID: " + rowId + ", UUID: " + book.getId());
        }
    }
    public void updateBook(Book book) {
        String uuidString = book.getId().toString();
        ContentValues values = getContentValues(book);
        int rowsUpdated = mDatabase.update(BookDbSchema.BookTable.NAME, values,
                BookDbSchema.BookTable.Cols.UUID + " = ?",
                new String[]{uuidString});

        if (rowsUpdated == 0) {
            Log.e(TAG, " ОШИБКА: Книга с UUID " + uuidString + " не найдена в БД!");
            addBook(book);
            Log.d(TAG, " Книга была добавлена заново вместо обновления");
        } else {
            Log.d(TAG, " Книга обновлена. UUID: " + uuidString + ", строк обновлено: " + rowsUpdated);
        }
    }
    public void deleteBook(Book book) {
        String uuidString = book.getId().toString();
        int rowsDeleted = mDatabase.delete(BookDbSchema.BookTable.NAME,
                BookDbSchema.BookTable.Cols.UUID + " = ?",
                new String[]{uuidString});
        Log.d(TAG, "🗑️ Книга удалена. UUID: " + uuidString + ", строк удалено: " + rowsDeleted);
    }
    public List<Book> getBooks() {
        List<Book> books = new ArrayList<>();
        BookCursorWrapper cursor = queryBooks(null, null);
        try {
            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                books.add(cursor.getBook());
                cursor.moveToNext();
            }
        } finally {
            cursor.close();
        }
        Log.d(TAG, " Получено книг из БД: " + books.size());
        return books;
    }
    public Book getBook(UUID id) {
        BookCursorWrapper cursor = queryBooks(
                BookDbSchema.BookTable.Cols.UUID + " = ?",
                new String[]{id.toString()}
        );
        try {
            if (cursor.getCount() == 0) {
                Log.d(TAG, " Книга с UUID " + id + " не найдена в БД");
                return null;
            }
            cursor.moveToFirst();
            Book book = cursor.getBook();
            Log.d(TAG, " Книга найдена: " + book.getTitle());
            return book;
        } finally {
            cursor.close();
        }
    }
    private BookCursorWrapper queryBooks(String whereClause, String[] whereArgs) {
        Cursor cursor = mDatabase.query(
                BookDbSchema.BookTable.NAME,
                null,           // columns
                whereClause,    // where
                whereArgs,      // whereArgs
                null,           // groupBy
                null,           // having
                null            // orderBy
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