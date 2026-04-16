package ru.tarasova.myapplication;

import java.util.Date;
import java.util.UUID;

public class Book {
    private UUID mId;
    private String mTitle;
    private Date mDate;
    private boolean mReaded;

    public Book() {
        this(UUID.randomUUID());
    }

    public Book(UUID id) {
        mId = id != null ? id : UUID.randomUUID();  // ← Защита от null
        mDate = new Date();
        mTitle = "";
        mReaded = false;
    }

    public UUID getId() {
        return mId;
    }

    public String getTitle() {
        return mTitle;
    }

    public void setTitle(String title) {
        mTitle = title != null ? title : "";
    }

    public Date getDate() {
        return mDate;
    }

    public void setDate(Date date) {
        mDate = date != null ? date : new Date();
    }

    public boolean isReaded() {
        return mReaded;
    }

    public void setReaded(boolean readed) {
        mReaded = readed;
    }
    public String getPhotoFilename() {
        return "IMG_" + getId().toString() + ".jpg";
    }
}
