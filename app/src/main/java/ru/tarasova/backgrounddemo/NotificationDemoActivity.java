package ru.tarasova.backgrounddemo;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

public class NotificationDemoActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "demo_channel";
    private static final String CHANNEL_NAME = "Демонстрационный канал";
    private static final int NOTIFICATION_ID = 1001;

    private NotificationManager mNotificationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_demo);

        // Для Android 13+ запрашиваем разрешение на уведомления
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }

        mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        createNotificationChannel();
        initButtons();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Канал для демонстрации уведомлений");
            channel.enableVibration(true);
            channel.setShowBadge(true);
            mNotificationManager.createNotificationChannel(channel);
        }
    }

    private void initButtons() {
        Button simpleButton = findViewById(R.id.simple_notification_button);
        Button actionButton = findViewById(R.id.action_notification_button);
        Button progressButton = findViewById(R.id.progress_notification_button);
        Button bigTextButton = findViewById(R.id.big_text_notification_button);
        Button bigPictureButton = findViewById(R.id.big_picture_notification_button);
        Button cancelButton = findViewById(R.id.cancel_notification_button);

        simpleButton.setOnClickListener(v -> showSimpleNotification());
        actionButton.setOnClickListener(v -> showActionNotification());
        progressButton.setOnClickListener(v -> showProgressNotification());
        bigTextButton.setOnClickListener(v -> showBigTextNotification());
        bigPictureButton.setOnClickListener(v -> showBigPictureNotification());
        cancelButton.setOnClickListener(v -> mNotificationManager.cancel(NOTIFICATION_ID));
    }

    private void showSimpleNotification() {
        Intent intent = new Intent(this, NotificationDemoActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Простое уведомление")
                .setContentText("Это пример простого уведомления")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showActionNotification() {
        Intent okIntent = new Intent(this, NotificationDemoActivity.class);
        okIntent.putExtra("action", "OK");
        PendingIntent okPendingIntent = PendingIntent.getActivity(
                this, 1, okIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent cancelIntent = new Intent(this, NotificationDemoActivity.class);
        cancelIntent.putExtra("action", "CANCEL");
        PendingIntent cancelPendingIntent = PendingIntent.getActivity(
                this, 2, cancelIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Уведомление с действиями")
                .setContentText("Выберите действие")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .addAction(android.R.drawable.ic_menu_more, "OK", okPendingIntent)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Отмена", cancelPendingIntent)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showProgressNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Загрузка файла")
                .setContentText("Идёт загрузка...")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setProgress(100, 0, false);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());

        new Handler().postDelayed(() -> updateProgress(30), 1000);
        new Handler().postDelayed(() -> updateProgress(60), 2000);
        new Handler().postDelayed(() -> {
            updateProgress(100);
            showProgressComplete();
        }, 3000);
    }

    private void updateProgress(int progress) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Загрузка файла")
                .setContentText("Загружено " + progress + "%")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setProgress(100, progress, false);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showProgressComplete() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Загрузка завершена")
                .setContentText("Файл успешно загружен")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setProgress(0, 0, false)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showBigTextNotification() {
        String longText = "Это очень длинный текст уведомления. " +
                "Обычное уведомление показывает только первую строку, " +
                "но если использовать BigTextStyle, можно показать весь текст. " +
                "Пользователь может развернуть уведомление, чтобы увидеть полное содержимое. " +
                "Это полезно для отображения подробных сообщений, логов или ошибок.";

        NotificationCompat.BigTextStyle bigTextStyle = new NotificationCompat.BigTextStyle()
                .bigText(longText)
                .setBigContentTitle("Большое уведомление")
                .setSummaryText("Дополнительная информация");

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Уведомление с большим текстом")
                .setContentText(longText.substring(0, 50) + "...")
                .setStyle(bigTextStyle)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID + 1, builder.build());
    }

    // Уведомление с изображением (BigPictureStyle)
    private void showBigPictureNotification() {
        // Создаём Bitmap программно (без внешнего файла)
        Bitmap bitmap = Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(0xFF2196F3);  // Синий фон
        Paint paint = new Paint();
        paint.setColor(0xFFFFFFFF);
        paint.setTextSize(40);
        canvas.drawText("Изображение", 120, 150, paint);
        paint.setTextSize(25);
        canvas.drawText("BigPictureStyle", 110, 220, paint);

        NotificationCompat.BigPictureStyle bigPictureStyle = new NotificationCompat.BigPictureStyle()
                .bigPicture(bitmap)
                .setBigContentTitle("Уведомление с изображением")
                .setSummaryText("Это уведомление использует BigPictureStyle");

        Intent intent = new Intent(this, NotificationDemoActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Уведомление с изображением")
                .setContentText("Разверните уведомление, чтобы увидеть картинку")
                .setStyle(bigPictureStyle)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID + 2, builder.build());
    }
}