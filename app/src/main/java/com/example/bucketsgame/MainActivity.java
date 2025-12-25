package com.example.bucketsgame;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final String[] labels = {"В8", "В5", "В3"};
    private final int[] maxVolumes = {8, 5, 3};
    // Начальное: 9 литров (8 + 1 + 0)
    private int[] currentVolumes = {8, 1, 0};

    private BucketView bucket1, bucket2, bucket3;
    private TextView scoreText, bestText, historyText;
    private Button[] sourceButtons = new Button[3];
    private LinearLayout targetLayout;
    private Button targetA, targetB;
    private Button restartBtn, hintBtn;

    private int selectedSource = -1;
    private int score = 0;
    private int bestScore = Integer.MAX_VALUE;
    private final StringBuilder history = new StringBuilder();

    private SharedPreferences prefs;

    // Реальный короткий путь к победе (3,3,3) — всего 3 хода
    private final List<int[]> solutionPath = Arrays.asList(
            new int[]{8, 1, 0},  // старт
            new int[]{5, 1, 3},  // из В8 в В3 (половина 8 = 4, но space=3 → 3 л)
            new int[]{3, 3, 3},  // из В8 в В5 (половина 5 = 2, space=4 → 2 л, но ждём правильный)
            new int[]{3, 3, 3}   // финал (дублируем для удобства)
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("Григорьева - Вёдра");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs = getSharedPreferences("BucketsGame", MODE_PRIVATE);

        bucket1 = findViewById(R.id.bucket1);
        bucket2 = findViewById(R.id.bucket2);
        bucket3 = findViewById(R.id.bucket3);

        scoreText = findViewById(R.id.score_text);
        bestText = findViewById(R.id.best_text);
        historyText = findViewById(R.id.history);

        sourceButtons[0] = findViewById(R.id.source1);
        sourceButtons[1] = findViewById(R.id.source2);
        sourceButtons[2] = findViewById(R.id.source3);

        targetLayout = findViewById(R.id.target_layout);
        targetA = findViewById(R.id.target_a);
        targetB = findViewById(R.id.target_b);

        restartBtn = findViewById(R.id.restart);
        hintBtn = findViewById(R.id.hint);

        restartBtn.setOnClickListener(v -> restartGame());
        hintBtn.setOnClickListener(v -> showHint());

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            sourceButtons[i].setOnClickListener(v -> selectSource(idx));
        }

        initGame();

        if (!prefs.getBoolean("rules_shown", false)) {
            showWinConditionDialog();
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("rules_shown", true);
            editor.apply();
        }
    }

    private void showWinConditionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Правила игры «Вёдра»")
                .setMessage("Цель игры:\n\n" +
                        "Сделать количество воды одинаковым во всех трёх вёдрах — по 3 литра в каждом.\n\n" +
                        "Общий объём воды: 9 литров.\n\n" +
                        "Правила переливания:\n" +
                        "• Берётся половина воды из выбранного ведра.\n" +
                        "• При нечётном количестве большая часть остаётся в источнике.\n" +
                        "• Нельзя перелить больше, чем помещается в приёмник.\n\n" +
                        "Удачи!")
                .setPositiveButton("Начать игру", (dialog, which) -> dialog.dismiss())
                .setCancelable(false)
                .show();
    }

    private void initGame() {
        currentVolumes = new int[]{8, 1, 0};
        bucket1.setVolume(8, 8);
        bucket2.setVolume(5, 1);
        bucket3.setVolume(3, 0);
        updateUI();
    }

    private void selectSource(int index) {
        selectedSource = index;
        targetLayout.setVisibility(View.VISIBLE);

        int[] targets = new int[2];
        int k = 0;
        for (int i = 0; i < 3; i++) if (i != index) targets[k++] = i;

        targetA.setText(labels[targets[0]]);
        targetA.setTag(targets[0]);
        targetA.setOnClickListener(v -> pour((Integer) v.getTag()));

        targetB.setText(labels[targets[1]]);
        targetB.setTag(targets[1]);
        targetB.setOnClickListener(v -> pour((Integer) v.getTag()));
    }

    private void pour(int targetIdx) {
        int sourceIdx = selectedSource;
        if (sourceIdx == -1) return;

        int sourceVol = currentVolumes[sourceIdx];
        int targetVol = currentVolumes[targetIdx];
        int targetMax = maxVolumes[targetIdx];

        if (sourceVol == 0 || targetVol == targetMax) {
            targetLayout.setVisibility(View.GONE);
            selectedSource = -1;
            return;
        }

        int half = sourceVol / 2;
        int space = targetMax - targetVol;
        int amount = Math.min(half, space);

        if (amount > 0) {
            String was = "Было: " + labels[sourceIdx] + ": " + sourceVol + " | " + labels[targetIdx] + ": " + targetVol;
            currentVolumes[sourceIdx] -= amount;
            currentVolumes[targetIdx] += amount;
            String became = " / Стало: " + labels[sourceIdx] + ": " + currentVolumes[sourceIdx] + " | " + labels[targetIdx] + ": " + currentVolumes[targetIdx];
            history.append(was).append(became).append("\n");
            historyText.setText(history.toString());

            score++;
            updateUI();
        }

        targetLayout.setVisibility(View.GONE);
        selectedSource = -1;
    }

    private void updateUI() {
        scoreText.setText("Счёт: " + score);
        bestText.setText("Лучший: " + (bestScore == Integer.MAX_VALUE ? "-" : bestScore));

        bucket1.setVolume(8, currentVolumes[0]);
        bucket2.setVolume(5, currentVolumes[1]);
        bucket3.setVolume(3, currentVolumes[2]);

        if (currentVolumes[0] == 3 && currentVolumes[1] == 3 && currentVolumes[2] == 3) {
            if (score < bestScore) {
                bestScore = score;
                bestText.setText("Лучший: " + bestScore);
            }
            showVictoryDialog();
        }
    }

    private void showVictoryDialog() {
        new AlertDialog.Builder(this)
                .setTitle("🎉 Победа!")
                .setMessage("Поздравляем!\n\n" +
                        "Вы успешно сделали по 3 литра воды в каждом ведре.\n\n" +
                        "Количество ходов: " + score + "\n" +
                        "Лучший результат: " + (bestScore == Integer.MAX_VALUE ? "-" : bestScore))
                .setPositiveButton("Новая игра", (dialog, which) -> restartGame())
                .setNegativeButton("Закрыть", (dialog, which) -> dialog.dismiss())
                .setCancelable(false)
                .show();
    }

    private void restartGame() {
        currentVolumes = new int[]{8, 1, 0};
        score = 0;
        history.setLength(0);
        historyText.setText("");
        targetLayout.setVisibility(View.GONE);
        selectedSource = -1;
        initGame();
    }

    private void showHint() {
        int[] current = currentVolumes.clone();

        for (int i = 0; i < solutionPath.size() - 1; i++) {
            if (Arrays.equals(current, solutionPath.get(i))) {
                int[] next = solutionPath.get(i + 1);

                for (int s = 0; s < 3; s++) {
                    for (int t = 0; t < 3; t++) {
                        if (s == t) continue;

                        int half = current[s] / 2;
                        int space = maxVolumes[t] - current[t];
                        int amt = Math.min(half, space);

                        if (amt > 0) {
                            int[] simulated = current.clone();
                            simulated[s] -= amt;
                            simulated[t] += amt;

                            if (Arrays.equals(simulated, next)) {
                                Toast.makeText(this, "Подсказка: Перелейте из " + labels[s] + " в " + labels[t], Toast.LENGTH_LONG).show();
                                return;
                            }
                        }
                    }
                }
            }
        }

        Toast.makeText(this, "Подсказка недоступна для текущего состояния", Toast.LENGTH_SHORT).show();
    }
}