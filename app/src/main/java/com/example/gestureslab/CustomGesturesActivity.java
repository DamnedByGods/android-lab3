package com.example.gestureslab;

import android.gesture.Gesture;
import android.gesture.GestureLibraries;
import android.gesture.GestureLibrary;
import android.gesture.GestureOverlayView;
import android.gesture.Prediction;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.util.ArrayList;
import java.util.Random;

public class CustomGesturesActivity extends AppCompatActivity
        implements GestureOverlayView.OnGesturePerformedListener {

    private GestureLibrary gLib;
    private Gesture lastDrawnGesture;
    private EditText etGestureName;
    private TextView tvGameStatus;
    private TextView tvRecognizedResult;

    private final StringBuilder currentNumber = new StringBuilder();
    private int secretNumber = 42;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_gestures);

        etGestureName = findViewById(R.id.etGestureName);
        tvGameStatus = findViewById(R.id.tvGameStatus);
        tvRecognizedResult = findViewById(R.id.tvRecognizedResult);

        File gestureFile = new File(getFilesDir(), "user_gestures");
        gLib = GestureLibraries.fromFile(gestureFile);
        if (gestureFile.exists()) {
            gLib.load();
        }

        GestureOverlayView overlay = findViewById(R.id.gestureOverlayView1);
        overlay.addOnGesturePerformedListener(this);

        Button btnSaveGesture = findViewById(R.id.btnSaveGesture);
        Button btnNewGame = findViewById(R.id.btnNewGame);
        Button btnClearNumber = findViewById(R.id.btnClearNumber);

        btnSaveGesture.setOnClickListener(v -> saveCurrentGesture());
        btnNewGame.setOnClickListener(v -> startNewGame());
        btnClearNumber.setOnClickListener(v -> {
            currentNumber.setLength(0);
            updateStatusText("Ввод сброшен");
        });

        startNewGame();
    }

    private void startNewGame() {
        secretNumber = new Random().nextInt(99) + 1;
        currentNumber.setLength(0);
        tvGameStatus.setText("Игра «Угадайка»: загадано число от 1 до 99! Рисуйте цифры и жест 'S'.");
        updateStatusText("Ожидание жеста");
    }

    private void saveCurrentGesture() {
        String name = etGestureName.getText().toString().trim();
        if (lastDrawnGesture == null) {
            Toast.makeText(this, "Сначала нарисуйте жест на тёмном поле ниже", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(name)) {
            etGestureName.setError("Введите имя жеста (0..9 или S)");
            return;
        }
        gLib.addGesture(name, lastDrawnGesture);
        gLib.save();
        etGestureName.setText("");
        updateStatusText("Жест '" + name + "' сохранён");
        Toast.makeText(this, "Жест '" + name + "' добавлен в библиотеку!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onGesturePerformed(GestureOverlayView overlay, Gesture gesture) {
        lastDrawnGesture = gesture;
        if (gLib.getGestureEntries().isEmpty()) {
            updateStatusText("Нарисован жест (введите имя сверху и нажмите «Сохранить жест»)");
            return;
        }

        ArrayList<Prediction> predictions = gLib.recognize(gesture);
        if (!predictions.isEmpty() && predictions.get(0).score > 1.5) {
            String recognized = predictions.get(0).name;
            if (recognized.equalsIgnoreCase("S")) {
                checkGuessedNumber();
            } else if (recognized.matches("[0-9]")) {
                currentNumber.append(recognized);
                updateStatusText("Распознана цифра: " + recognized);
            } else {
                updateStatusText("Распознан жест: " + recognized);
            }
        } else {
            updateStatusText("Жест не распознан (попробуйте снова или сохраните как новый)");
        }
    }

    private void checkGuessedNumber() {
        if (currentNumber.length() == 0) {
            Toast.makeText(this, "Сначала введите хотя бы одну цифру", Toast.LENGTH_SHORT).show();
            return;
        }
        int guess = Integer.parseInt(currentNumber.toString());
        if (guess == secretNumber) {
            tvGameStatus.setText("Победа! Вы угадали число " + secretNumber + "!");
        } else if (guess < secretNumber) {
            tvGameStatus.setText("Загаданное число БОЛЬШЕ, чем " + guess + ". Попробуйте ещё!");
        } else {
            tvGameStatus.setText("Загаданное число МЕНЬШЕ, чем " + guess + ". Попробуйте ещё!");
        }
        currentNumber.setLength(0);
        updateStatusText("Проверка выполнена (жест S)");
    }

    private void updateStatusText(String lastAction) {
        String numStr = currentNumber.length() == 0 ? "[пусто]" : currentNumber.toString();
        int totalGestures = gLib.getGestureEntries().size();
        tvRecognizedResult.setText("Число: " + numStr + " | Жестов в базе: " + totalGestures + "\n(" + lastAction + ")");
    }
}
