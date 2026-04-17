package ru.tarasova.backgrounddemo;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.util.Random;

public class BackgroundDemoActivity extends AppCompatActivity {

    // ========== Таймер ==========
    private TextView mTimerText;
    private Button mStartTimerButton;
    private Button mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;

    // ========== Фоновая загрузка (Задания 1 и 2) ==========
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private Button mStartLoadingButton;
    private Button mCancelLoadingButton;
    private LoadingTask mLoadingTask;

    // ========== Параллельные задачи (Задание 3) ==========
    private ProgressBar mParallelProgress1, mParallelProgress2, mParallelProgress3;
    private TextView mParallelText1, mParallelText2, mParallelText3;
    private TextView mParallelResultText;
    private Button mStartParallelButton;
    private Button mCancelParallelButton;
    private ParallelTask mParallelTask1, mParallelTask2, mParallelTask3;
    private int mCompletedParallelTasks = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);

        initTimerUI();
        initLoadingUI();
        initParallelUI();
    }

    // ========== Таймер ==========
    private void initTimerUI() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);

        mStartTimerButton.setOnClickListener(v -> startTimer());
        mStopTimerButton.setOnClickListener(v -> stopTimer());
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        runTimer();
    }

    private void runTimer() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                if (mTimerRunning) {
                    mSeconds++;
                    mTimerText.setText(mSeconds + " секунд");
                    mHandler.postDelayed(this, 1000);
                }
            }
        });
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
    }

    // ========== Фоновая загрузка (Задания 1 и 2) ==========
    private void initLoadingUI() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);
        mCancelLoadingButton = findViewById(R.id.cancel_loading_button);

        mStartLoadingButton.setOnClickListener(v -> startLoading());
        mCancelLoadingButton.setOnClickListener(v -> cancelLoading());
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mCancelLoadingButton.setEnabled(true);
        mResultText.setText("");
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");

        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100);
    }

    private void cancelLoading() {
        if (mLoadingTask != null && mLoadingTask.getStatus() == AsyncTask.Status.RUNNING) {
            mLoadingTask.cancel(true);
            mCancelLoadingButton.setEnabled(false);
            mResultText.setText("Отмена загрузки...");
        }
    }

    // AsyncTask для фоновой загрузки (с отменой и обработкой ошибок)
    private class LoadingTask extends AsyncTask<Integer, Integer, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setText("Начинаем загрузку...");
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];
            Random random = new Random();

            try {
                for (int i = 1; i <= max; i++) {
                    // Задание 1: проверка на отмену
                    if (isCancelled()) {
                        return "Загрузка отменена пользователем";
                    }

                    // Задание 2: эмуляция ошибки сети (30% вероятность на 50-м элементе)
                    if (i == 50 && random.nextInt(100) < 30) {
                        throw new IOException("Сетевая ошибка: потеряно соединение с сервером");
                    }

                    Thread.sleep(100);
                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Загрузка прервана";
            } catch (IOException e) {
                return "ОШИБКА: " + e.getMessage();
            }
            return "Загрузка завершена! Загружено " + max + " элементов";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            mResultText.setText(result);
            if (result != null && result.startsWith("ОШИБКА:")) {
                mResultText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                mResultText.setTextColor(getResources().getColor(android.R.color.black));
            }
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
        }

        @Override
        protected void onCancelled(String result) {
            mResultText.setText(result != null ? result : "Загрузка отменена");
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            mProgressBar.setProgress(0);
            mProgressText.setText("Прогресс: 0%");
        }
    }

    // ========== Параллельные задачи (Задание 3) ==========
    private void initParallelUI() {
        mParallelProgress1 = findViewById(R.id.parallel_progress_1);
        mParallelProgress2 = findViewById(R.id.parallel_progress_2);
        mParallelProgress3 = findViewById(R.id.parallel_progress_3);

        mParallelText1 = findViewById(R.id.parallel_text_1);
        mParallelText2 = findViewById(R.id.parallel_text_2);
        mParallelText3 = findViewById(R.id.parallel_text_3);

        mParallelResultText = findViewById(R.id.parallel_result_text);
        mStartParallelButton = findViewById(R.id.start_parallel_button);
        mCancelParallelButton = findViewById(R.id.cancel_parallel_button);

        mStartParallelButton.setOnClickListener(v -> startParallelTasks());
        mCancelParallelButton.setOnClickListener(v -> cancelAllParallelTasks());
    }

    private void startParallelTasks() {
        mCompletedParallelTasks = 0;
        mParallelResultText.setText("🚀 Запущены 3 параллельные задачи...");
        mParallelResultText.setTextColor(getResources().getColor(android.R.color.black));

        mStartParallelButton.setEnabled(false);
        mCancelParallelButton.setEnabled(true);

        // Сброс прогресса
        resetParallelProgress(mParallelProgress1, mParallelText1);
        resetParallelProgress(mParallelProgress2, mParallelText2);
        resetParallelProgress(mParallelProgress3, mParallelText3);

        // Запуск 3 задач ПАРАЛЛЕЛЬНО через THREAD_POOL_EXECUTOR
        mParallelTask1 = new ParallelTask(1, mParallelProgress1, mParallelText1);
        mParallelTask2 = new ParallelTask(2, mParallelProgress2, mParallelText2);
        mParallelTask3 = new ParallelTask(3, mParallelProgress3, mParallelText3);

        mParallelTask1.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, 100);
        mParallelTask2.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, 100);
        mParallelTask3.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, 100);
    }

    private void resetParallelProgress(ProgressBar progressBar, TextView textView) {
        progressBar.setProgress(0);
        textView.setText("0%");
    }

    private void cancelAllParallelTasks() {
        if (mParallelTask1 != null && mParallelTask1.getStatus() != AsyncTask.Status.FINISHED) {
            mParallelTask1.cancel(true);
        }
        if (mParallelTask2 != null && mParallelTask2.getStatus() != AsyncTask.Status.FINISHED) {
            mParallelTask2.cancel(true);
        }
        if (mParallelTask3 != null && mParallelTask3.getStatus() != AsyncTask.Status.FINISHED) {
            mParallelTask3.cancel(true);
        }
        mCancelParallelButton.setEnabled(false);
        mParallelResultText.setText("⛔ Все параллельные задачи отменены");
    }

    private synchronized void onParallelTaskCompleted() {
        mCompletedParallelTasks++;
        if (mCompletedParallelTasks == 3) {
            mParallelResultText.setText("✅ Все 3 параллельные задачи успешно завершены!");
            mParallelResultText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            mStartParallelButton.setEnabled(true);
            mCancelParallelButton.setEnabled(false);
        }
    }

    // AsyncTask для параллельного выполнения
    private class ParallelTask extends AsyncTask<Integer, Integer, String> {
        private int mTaskId;
        private ProgressBar mProgressBar;
        private TextView mProgressText;
        private Random mRandom = new Random();

        public ParallelTask(int taskId, ProgressBar progressBar, TextView progressText) {
            mTaskId = taskId;
            mProgressBar = progressBar;
            mProgressText = progressText;
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];

            try {
                for (int i = 1; i <= max; i++) {
                    if (isCancelled()) {
                        return "Задача " + mTaskId + " отменена";
                    }

                    // Разная скорость выполнения для наглядности параллельности
                    int delay;
                    switch (mTaskId) {
                        case 1: delay = 60; break;  // быстрая
                        case 2: delay = 100; break; // средняя
                        default: delay = 140; break; // медленная
                    }
                    Thread.sleep(delay);

                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Задача " + mTaskId + " прервана";
            }
            return "Задача " + mTaskId + " завершена!";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText(percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            mParallelResultText.append("\n" + result);
            onParallelTaskCompleted();
        }

        @Override
        protected void onCancelled(String result) {
            String msg = (result != null) ? result : "Задача " + mTaskId + " отменена";
            mParallelResultText.append("\n" + msg);
            onParallelTaskCompleted();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mTimerRunning = false;
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
        cancelAllParallelTasks();
    }
}