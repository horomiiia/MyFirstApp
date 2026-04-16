package ru.tarasova.myapplication.database;

import android.database.Cursor;
import android.database.CursorWrapper;
import java.util.Date;
import java.util.UUID;

import ru.tarasova.myapplication.Book;

public class BookCursorWrapper extends CursorWrapper {
    public BookCursorWrapper(Cursor cursor) {
        super(cursor);
    }

    public Book getBook() {
        String uuidString = getString(getColumnIndex(BookDbSchema.BookTable.Cols.UUID));
        String title = getString(getColumnIndex(BookDbSchema.BookTable.Cols.TITLE));
        long date = getLong(getColumnIndex(BookDbSchema.BookTable.Cols.DATE));
        int isReaded = getInt(getColumnIndex(BookDbSchema.BookTable.Cols.READED));

        // ВАЖНО: используем UUID из БД, а не создаем новый!
        UUID uuid = uuidString != null ? UUID.fromString(uuidString) : UUID.randomUUID();
        Book book = new Book(uuid);  // ← Передаем UUID в конструктор!

        book.setTitle(title);
        book.setDate(new Date(date));
        book.setReaded(isReaded != 0);
        return book;
    }
}