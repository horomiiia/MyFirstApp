package ru.tarasova.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class BookFragment extends Fragment {
    private static final String TAG = "BookFragment";
    private static final String ARG_BOOK_ID = "book_id";
    private static final String DIALOG_DATE = "DialogDate";
    private static final int REQUEST_DATE = 0;

    private Book mBook;
    private EditText mTitleField;
    private CheckBox mReadedCheckBox;
    private Button mDateButton;
    private Button mReportButton;
    private boolean mIsDeleted = false;
    private boolean mIsNewBook = false;
    private Button mOpenBrowserButton;
    private static final int REQUEST_SELECT_IMAGE = 1;
    private Button mSelectImageButton;
    private Button mSendWithImageButton;
    private ImageView mBookCover;
    private Uri mImageUri;
    public static BookFragment newInstance(UUID bookId) {
        Bundle args = new Bundle();
        args.putSerializable(ARG_BOOK_ID, bookId);
        BookFragment fragment = new BookFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() вызван");

        UUID bookId = (UUID) getArguments().getSerializable(ARG_BOOK_ID);
        Log.d(TAG, "Получен UUID из аргументов: " + bookId);

        if (bookId == null) {
            Log.e(TAG, "ОШИБКА: bookId == null!");
            mBook = new Book();
            mIsNewBook = true;
        } else {
            mBook = BookLab.get(getActivity()).getBook(bookId);
            if (mBook == null) {
                Log.e(TAG, "Книга не найдена в БД! Создаём новую с ID: " + bookId);
                mBook = new Book(bookId);
                mIsNewBook = true;
            } else {
                Log.d(TAG, "Книга ЗАГРУЖЕНА: " + mBook.getTitle() + " (UUID: " + mBook.getId() + ")");
                mIsNewBook = false;
            }
        }

        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView() вызван");
        View view = inflater.inflate(R.layout.fragment_book, container, false);

        if (mBook == null) {
            Log.e(TAG, "mBook is null! Создаём новую книгу.");
            mBook = new Book();
            mIsNewBook = true;
        }

        mTitleField = view.findViewById(R.id.book_title);
        mTitleField.setText(mBook.getTitle());
        mTitleField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mBook.setTitle(s.toString());
                Log.d(TAG, "Название книги: " + mBook.getTitle());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        mDateButton = view.findViewById(R.id.book_date);
        updateDate();

        mDateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager manager = getParentFragmentManager();
                DatePickerFragment dialog = DatePickerFragment.newInstance(mBook.getDate());
                dialog.setTargetFragment(BookFragment.this, REQUEST_DATE);
                dialog.show(manager, DIALOG_DATE);
            }
        });

        mReadedCheckBox = view.findViewById(R.id.book_reader);
        mReadedCheckBox.setChecked(mBook.isReaded());
        mReadedCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            mBook.setReaded(isChecked);
            Log.d(TAG, "Прочитана: " + isChecked);
        });
        // Выбор изображения
        mSelectImageButton = view.findViewById(R.id.book_select_image);
        mBookCover = view.findViewById(R.id.book_cover);
        mSelectImageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                PackageManager packageManager = getActivity().getPackageManager();
                if (intent.resolveActivity(packageManager) != null) {
                    startActivityForResult(intent, REQUEST_SELECT_IMAGE);
                } else {
                    Toast.makeText(getActivity(), "Нет приложения для выбора изображения", Toast.LENGTH_SHORT).show();
                }
            }
        });

// Отправка с изображением
        mSendWithImageButton = view.findViewById(R.id.book_send_with_image);
        mSendWithImageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_SEND);

                if (mImageUri != null) {
                    intent.setType("image/*");
                    intent.putExtra(Intent.EXTRA_STREAM, mImageUri);
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } else {
                    intent.setType("text/plain");
                }

                intent.putExtra(Intent.EXTRA_TEXT, getBookReport());
                intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.book_report_subject));

                PackageManager packageManager = getActivity().getPackageManager();
                if (intent.resolveActivity(packageManager) != null) {
                    Intent chooserIntent = Intent.createChooser(intent, getString(R.string.send_report));
                    startActivity(chooserIntent);
                } else {
                    Toast.makeText(getActivity(), "Нет приложений для отправки", Toast.LENGTH_SHORT).show();
                }
            }
        });
// Настройка кнопки открытия в браузере
        mOpenBrowserButton = view.findViewById(R.id.book_open_browser);
        mOpenBrowserButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String bookTitle = mBook.getTitle();
                if (bookTitle != null && !bookTitle.trim().isEmpty()) {
                    String searchQuery = bookTitle.replace(" ", "+");
                    Uri webPage = Uri.parse("https://www.google.com/search?q=" + searchQuery);
                    Intent intent = new Intent(Intent.ACTION_VIEW, webPage);

                    PackageManager packageManager = getActivity().getPackageManager();
                    if (intent.resolveActivity(packageManager) != null) {
                        startActivity(intent);
                    } else {
                        Toast.makeText(getActivity(), "Нет браузера для открытия ссылки", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), "Название книги не указано", Toast.LENGTH_SHORT).show();
                }
            }
        });
        // Настройка кнопки отправки отчёта
        mReportButton = view.findViewById(R.id.book_report);
        mReportButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT, getBookReport());
                intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.book_report_subject));

                // Проверяем, есть ли приложения для обработки интента
                PackageManager packageManager = getActivity().getPackageManager();
                if (intent.resolveActivity(packageManager) != null) {
                    Intent chooserIntent = Intent.createChooser(intent, getString(R.string.send_report));
                    startActivity(chooserIntent);
                } else {
                    Toast.makeText(getActivity(),
                            "Нет приложений для отправки сообщений",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        return view;
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.fragment_book, menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_item_delete_book) {
            if (getActivity() != null) {
                if (!mIsNewBook) {
                    Book existingBook = BookLab.get(getActivity()).getBook(mBook.getId());
                    if (existingBook != null) {
                        BookLab.get(getActivity()).deleteBook(mBook);
                        Log.d(TAG, "Книга УДАЛЕНА из БД: " + mBook.getTitle());
                    }
                } else {
                    Log.d(TAG, "Новая книга удалена до сохранения");
                }
            }
            mIsDeleted = true;
            if (getActivity() != null) {
                getActivity().finish();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK) {
            return;
        }
        if (requestCode == REQUEST_DATE) {
            Date date = (Date) data.getSerializableExtra(DatePickerFragment.EXTRA_DATE);
            mBook.setDate(date);
            updateDate();
            Log.d(TAG, "Дата обновлена: " + date);
        }
        if (requestCode == REQUEST_SELECT_IMAGE && resultCode == Activity.RESULT_OK) {
            mImageUri = data.getData();
            mBookCover.setImageURI(mImageUri);
            Log.d(TAG, "Изображение выбрано: " + mImageUri);
        }
    }

    @Override
    public void onPause() {
        super.onPause();

        if (mIsDeleted) {
            Log.d(TAG, "Книга была удалена, пропускаем сохранение");
            return;
        }

        if (getActivity() == null) return;

        BookLab bookLab = BookLab.get(getActivity());

        if (mIsNewBook) {
            // Новая книга
            boolean hasTitle = mBook.getTitle() != null && !mBook.getTitle().trim().isEmpty();
            if (hasTitle) {
                bookLab.addBook(mBook);
                Log.d(TAG, "✅ НОВАЯ книга сохранена: " + mBook.getTitle());
            } else {
                Log.d(TAG, "⏭️ Новая книга без названия, не сохранена");
            }
        } else {
            // Существующая книга - ОБНОВЛЯЕМ
            bookLab.updateBook(mBook);
            Log.d(TAG, "✅ Существующая книга ОБНОВЛЕНА: " + mBook.getTitle());
        }
    }

    private void updateDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        mDateButton.setText(sdf.format(mBook.getDate()));
    }

    private String getBookReport() {
        // Определяем статус прочтения
        String readedString;
        if (mBook.isReaded()) {
            readedString = getString(R.string.book_report_readed);
        } else {
            readedString = getString(R.string.book_report_unreaded);
        }

        // Форматируем дату в удобочитаемый вид
        String dateString = DateFormat.getDateFormat(getActivity()).format(mBook.getDate());

        // Формируем отчёт с использованием форматной строки
        String report = getString(R.string.book_report,
                mBook.getTitle(),
                dateString,
                readedString);

        return report;
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() вызван");
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() вызван");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView() вызван");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() вызван");
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d(TAG, "onDetach() вызван");
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() вызван");
        if (mBook != null && mBook.getTitle() != null && !mBook.getTitle().isEmpty()) {
            Log.d(TAG, "Сохраненное название: " + mBook.getTitle());
        }
    }
}