package com.example.a371;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;

public class DrawView extends View {

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path roofPath = new Path();
    private final Path windowCirclePath = new Path();

    public DrawView(Context context) {
        super(context);
        init();
    }

    public DrawView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        fillPaint.setStyle(Paint.Style.FILL);

        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setColor(Color.BLACK);

        linePaint.setStyle(Paint.Style.STROKE);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();
        float s = Math.min(w / 800f, h / 600f);
        float dx = (w - 800f * s) / 2f;
        float groundY = h * 0.72f;

        int skyColor = Color.rgb(215, 240, 255);
        int grassColor = Color.rgb(45, 145, 45);
        int wallColor = Color.rgb(225, 190, 130);
        int roofColor = Color.rgb(165, 65, 50);
        int doorColor = Color.rgb(120, 70, 35);
        int windowBg = Color.rgb(175, 225, 255);
        int treeGreen = Color.rgb(40, 175, 55);

        strokePaint.setStrokeWidth(2f * s);

        // 1. Небо и трава
        canvas.drawColor(skyColor);
        fillPaint.setColor(grassColor);
        canvas.drawRect(0, groundY, w, h, fillPaint);
        canvas.drawLine(0, groundY, w, groundY, strokePaint);

        // 2. Солнце в правом верхнем углу и лучи
        float sunX = w - 65f * s;
        float sunY = 65f * s;
        float sunR = 45f * s;
        fillPaint.setColor(Color.YELLOW);
        canvas.drawCircle(sunX, sunY, sunR, fillPaint);
        canvas.drawCircle(sunX, sunY, sunR, strokePaint);

        linePaint.setColor(Color.rgb(255, 200, 0));
        linePaint.setStrokeWidth(3f * s);
        for (int angle = 105; angle <= 175; angle += 10) {
            double rad = Math.toRadians(angle);
            float startX = sunX + (float) Math.cos(rad) * (sunR + 8f * s);
            float startY = sunY + (float) Math.sin(rad) * (sunR + 8f * s);
            float endX = sunX + (float) Math.cos(rad) * (sunR + 140f * s);
            float endY = sunY + (float) Math.sin(rad) * (sunR + 140f * s);
            canvas.drawLine(startX, startY, endX, endY, linePaint);
        }

        // 3. Дом (стены, труба и крыша)
        float houseLeft = dx + 70f * s;
        float houseRight = dx + 290f * s;
        float houseBottom = groundY + 95f * s;
        float houseTop = houseBottom - 160f * s;

        // Труба на крыше
        fillPaint.setColor(roofColor);
        canvas.drawRect(houseRight - 65f * s, houseTop - 115f * s, houseRight - 35f * s, houseTop - 30f * s, fillPaint);
        canvas.drawRect(houseRight - 65f * s, houseTop - 115f * s, houseRight - 35f * s, houseTop - 30f * s, strokePaint);

        // Стены
        fillPaint.setColor(wallColor);
        canvas.drawRect(houseLeft, houseTop, houseRight, houseBottom, fillPaint);
        canvas.drawRect(houseLeft, houseTop, houseRight, houseBottom, strokePaint);

        // Треугольная крыша
        fillPaint.setColor(roofColor);
        roofPath.reset();
        roofPath.moveTo(houseLeft - 15f * s, houseTop);
        roofPath.lineTo((houseLeft + houseRight) / 2f, houseTop - 125f * s);
        roofPath.lineTo(houseRight + 15f * s, houseTop);
        roofPath.close();
        canvas.drawPath(roofPath, fillPaint);
        canvas.drawPath(roofPath, strokePaint);

        // Круглое окно на чердаке с косыми линиями (цикл)
        float cx = (houseLeft + houseRight) / 2f;
        float cy = houseTop - 52f * s;
        float cr = 24f * s;
        fillPaint.setColor(windowBg);
        canvas.drawCircle(cx, cy, cr, fillPaint);

        windowCirclePath.reset();
        windowCirclePath.addCircle(cx, cy, cr, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(windowCirclePath);
        linePaint.setColor(Color.rgb(60, 90, 140));
        linePaint.setStrokeWidth(2f * s);
        for (float i = -cr * 2; i <= cr * 2; i += 8f * s) {
            canvas.drawLine(cx + cr + i, cy - cr, cx - cr + i, cy + cr, linePaint);
        }
        canvas.restore();
        canvas.drawCircle(cx, cy, cr, strokePaint);

        // Дверь слева с горизонтальными досками (цикл) и ручкой
        float doorLeft = houseLeft + 25f * s;
        float doorTop = houseTop + 40f * s;
        float doorRight = houseLeft + 90f * s;

        fillPaint.setColor(doorColor);
        canvas.drawRect(doorLeft, doorTop, doorRight, houseBottom, fillPaint);

        linePaint.setColor(Color.rgb(80, 45, 20));
        linePaint.setStrokeWidth(2f * s);
        for (float y = doorTop + 15f * s; y < houseBottom; y += 15f * s) {
            canvas.drawLine(doorLeft, y, doorRight, y, linePaint);
        }
        canvas.drawRect(doorLeft, doorTop, doorRight, houseBottom, strokePaint);

        fillPaint.setColor(Color.YELLOW);
        canvas.drawCircle(doorRight - 12f * s, (doorTop + houseBottom) / 2f, 4f * s, fillPaint);

        // Прямоугольное окно справа с сеткой (циклы)
        float winLeft = houseLeft + 125f * s;
        float winTop = houseTop + 40f * s;
        float winRight = houseRight - 25f * s;
        float winBottom = houseTop + 115f * s;

        fillPaint.setColor(windowBg);
        canvas.drawRect(winLeft, winTop, winRight, winBottom, fillPaint);

        linePaint.setColor(Color.rgb(60, 90, 140));
        linePaint.setStrokeWidth(2f * s);
        for (float x = winLeft + 14f * s; x < winRight; x += 14f * s) {
            canvas.drawLine(x, winTop, x, winBottom, linePaint);
        }
        for (float y = winTop + 15f * s; y < winBottom; y += 15f * s) {
            canvas.drawLine(winLeft, y, winRight, y, linePaint);
        }
        canvas.drawRect(winLeft, winTop, winRight, winBottom, strokePaint);

        // 4. Скамейка посередине
        float benchLeft = dx + 340f * s;
        float benchRight = dx + 495f * s;
        float seatTop = groundY + 42f * s;
        float seatBottom = seatTop + 15f * s;
        float legBottom = seatBottom + 32f * s;

        fillPaint.setColor(doorColor);
        canvas.drawRect(benchLeft + 22f * s, seatBottom, benchLeft + 38f * s, legBottom, fillPaint);
        canvas.drawRect(benchLeft + 22f * s, seatBottom, benchLeft + 38f * s, legBottom, strokePaint);

        canvas.drawRect(benchRight - 38f * s, seatBottom, benchRight - 22f * s, legBottom, fillPaint);
        canvas.drawRect(benchRight - 38f * s, seatBottom, benchRight - 22f * s, legBottom, strokePaint);

        canvas.drawRect(benchLeft, seatTop, benchRight, seatBottom, fillPaint);
        canvas.drawRect(benchLeft, seatTop, benchRight, seatBottom, strokePaint);

        // 5. Дерево справа
        float treeX = dx + 635f * s;
        float trunkTop = groundY + 35f * s;
        float trunkBottom = groundY + 105f * s;
        fillPaint.setColor(doorColor);
        canvas.drawRect(treeX - 12f * s, trunkTop, treeX + 12f * s, trunkBottom, fillPaint);
        canvas.drawRect(treeX - 12f * s, trunkTop, treeX + 12f * s, trunkBottom, strokePaint);

        float ovalLeft = treeX - 95f * s;
        float ovalRight = treeX + 95f * s;
        float ovalBottom = trunkTop + 10f * s;
        float ovalTop = ovalBottom - 260f * s;
        fillPaint.setColor(treeGreen);
        canvas.drawOval(ovalLeft, ovalTop, ovalRight, ovalBottom, fillPaint);
        canvas.drawOval(ovalLeft, ovalTop, ovalRight, ovalBottom, strokePaint);
    }
}
