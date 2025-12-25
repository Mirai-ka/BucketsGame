package com.example.bucketsgame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class BucketView extends View {

    private int maxVolume = 8;
    private int currentVolume = 0;

    private final Paint bucketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint waterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path bucketPath = new Path();
    private final Path clipPath = new Path();

    public BucketView(Context context, AttributeSet attrs) {
        super(context, attrs);

        bucketPaint.setColor(Color.rgb(180, 180, 180));
        bucketPaint.setStyle(Paint.Style.FILL);

        rimPaint.setColor(Color.rgb(100, 100, 100));
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(10);

        waterPaint.setColor(Color.argb(140, 50, 150, 255)); // Полупрозрачный синий

        textPaint.setColor(Color.BLACK);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setAntiAlias(true);
    }

    public void setVolume(int max, int current) {
        this.maxVolume = max;
        this.currentVolume = current;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();

        float topY = h * 0.2f;
        float bottomY = h * 0.85f;
        float leftTop = w * 0.2f;
        float rightTop = w * 0.8f;
        float leftBottom = w * 0.1f;
        float rightBottom = w * 0.9f;

        // Форма ведра
        bucketPath.reset();
        bucketPath.moveTo(leftTop, topY);
        bucketPath.lineTo(rightTop, topY);
        bucketPath.lineTo(rightBottom, bottomY);
        bucketPath.lineTo(leftBottom, bottomY);
        bucketPath.close();

        // Ручка
        rimPaint.setStrokeWidth(12);
        canvas.drawLine(w * 0.3f, topY - 30, w * 0.7f, topY - 30, rimPaint);
        canvas.drawArc(w * 0.25f, topY - 80, w * 0.75f, topY - 20, 0, 180, false, rimPaint);

        // Верхний обод
        canvas.drawLine(leftTop, topY, rightTop, topY, rimPaint);

        // Клиппинг для воды
        clipPath.reset();
        clipPath.addPath(bucketPath);
        canvas.save();
        canvas.clipPath(clipPath);

        // Вода
        if (currentVolume > 0) {
            float waterHeight = (bottomY - topY) * ((float) currentVolume / maxVolume);
            float waterTop = bottomY - waterHeight;
            canvas.drawRect(0, waterTop, w, bottomY + 50, waterPaint);
        }

        canvas.restore();

        // Контур ведра поверх воды
        rimPaint.setStrokeWidth(8);
        canvas.drawPath(bucketPath, rimPaint);

        // Максимум сверху
        textPaint.setTextSize(72);
        canvas.drawText(String.valueOf(maxVolume), w / 2, topY + 80, textPaint);

        // Текущее снизу
        textPaint.setTextSize(48);
        canvas.drawText(currentVolume + "/" + maxVolume, w / 2, bottomY + 70, textPaint);
    }
}