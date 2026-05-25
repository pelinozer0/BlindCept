package com.agreee.game.minigames;

import android.graphics.*;
import android.os.Bundle;
import android.os.Handler;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.agreee.game.R;
import com.agreee.game.utils.Constants;

public class FlappyAgreeActivity extends AppCompatActivity {
    private FlappyView flappyView;
    private int level;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minigame_flappy);

        level = getIntent().getIntExtra(Constants.EXTRA_LEVEL, 3);

        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(String.format("Madde %d: Kabul ediyor musun?", level));

        FrameLayout gameContainer = findViewById(R.id.gameContainer);
        flappyView = new FlappyView(this);
        gameContainer.addView(flappyView);
    }

    public class FlappyView extends View {
        private float birdY, birdVelocity;
        private float birdX = 100;
        private float birdSize = 72;
        private float gravity = 0.55f;
        private float jumpForce = -11.5f;
        private float scrollSpeed = 8f;
        private float scrollOffset = 0;

        private Paint birdPaint, pipePaint, bgPaint, textPaint, btnPaint, countdownPaint;
        private int[][] pipes;
        private int pipeWidth = 100;
        private int pipeGap = 320;
        private int pipeSpacing = 600;
        private boolean gameRunning = false;
        private boolean gameWon = false;
        private boolean countdownActive = true;
        private int countdownValue = 3;
        private Handler handler = new Handler();
        private float targetX;

        public FlappyView(android.content.Context context) {
            super(context);
            birdPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            birdPaint.setColor(Color.parseColor("#FFEB3B"));

            pipePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            pipePaint.setColor(Color.parseColor("#F44336"));

            bgPaint = new Paint();
            bgPaint.setColor(Color.parseColor("#87CEEB"));

            textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(50);
            textPaint.setTextAlign(Paint.Align.CENTER);

            btnPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            btnPaint.setColor(Color.parseColor("#A8D8A8"));

            countdownPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            countdownPaint.setColor(Color.WHITE);
            countdownPaint.setTextSize(200);
            countdownPaint.setTextAlign(Paint.Align.CENTER);
            countdownPaint.setTypeface(Typeface.DEFAULT_BOLD);
            countdownPaint.setShadowLayer(8, 0, 0, Color.BLACK);

            pipes = new int[4][2];
            startCountdown();
        }

        private void setupLevel(int width, int height) {
            birdY = Math.max(40, height / 2f - birdSize / 2f);
            birdVelocity = 0;
            scrollOffset = 0;

            int firstPipeX = width + 220;
            int safeTop = Math.max(60, (height - pipeGap) / 2);
            int maxTop = Math.max(safeTop, height - pipeGap - 90);

            for (int i = 0; i < pipes.length; i++) {
                pipes[i][0] = firstPipeX + i * pipeSpacing;
                if (i == 0) {
                    pipes[i][1] = safeTop;
                } else {
                    pipes[i][1] = 60 + (int) (Math.random() * Math.max(1, maxTop - 60));
                }
            }
            targetX = pipes[pipes.length - 1][0] + 520;
        }

        private void startCountdown() {
            countdownActive = true;
            countdownValue = 3;
            invalidate();

            handler.postDelayed(() -> {
                countdownValue = 2;
                invalidate();
                handler.postDelayed(() -> {
                    countdownValue = 1;
                    invalidate();
                    handler.postDelayed(() -> {
                        countdownValue = 0;
                        countdownActive = false;
                        gameRunning = true;
                        handler.post(gameLoop);
                    }, 1000);
                }, 1000);
            }, 1000);
        }

        private Runnable gameLoop = new Runnable() {
            @Override
            public void run() {
                if (gameRunning) {
                    update();
                    invalidate();
                    handler.postDelayed(this, 20); // Slightly slower tick for stability
                }
            }
        };

        private void update() {
            birdVelocity += gravity;
            birdY += birdVelocity;
            scrollOffset += scrollSpeed;

            if (birdY < 0) { birdY = 0; birdVelocity = 0; }
            if (birdY > getHeight() - birdSize) {
                gameOver();
                return;
            }

            for (int[] pipe : pipes) {
                float pipeScreenX = pipe[0] - scrollOffset;
                if (pipeScreenX > birdX - pipeWidth && pipeScreenX < birdX + birdSize) {
                    if (birdY < pipe[1] || birdY + birdSize > pipe[1] + pipeGap) {
                        gameOver();
                        return;
                    }
                }
            }

            float btnScreenX = targetX - scrollOffset;
            if (btnScreenX < birdX + birdSize && btnScreenX + 130 > birdX) {
                float btnTop = getHeight() / 2f - 35;
                float btnBottom = getHeight() / 2f + 35;
                if (birdY + birdSize > btnTop && birdY < btnBottom) {
                    gameWon = true;
                    gameRunning = false;
                    handler.postDelayed(() -> {
                        setResult(RESULT_OK);
                        finish();
                    }, 800);
                }
            }
        }

        private void gameOver() {
            gameRunning = false;
            handler.postDelayed(() -> {
                setResult(RESULT_CANCELED);
                finish();
            }, 1200);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawRect(0, 0, getWidth(), getHeight(), bgPaint);

            // Draw ground
            Paint groundPaint = new Paint();
            groundPaint.setColor(Color.parseColor("#8BC34A"));
            canvas.drawRect(0, getHeight() - 30, getWidth(), getHeight(), groundPaint);

            // Draw pipes
            for (int[] pipe : pipes) {
                float px = pipe[0] - scrollOffset;
                // Top pipe
                canvas.drawRect(px, 0, px + pipeWidth, pipe[1], pipePaint);
                // Pipe cap top
                canvas.drawRect(px - 5, pipe[1] - 20, px + pipeWidth + 5, pipe[1], pipePaint);
                // Bottom pipe
                canvas.drawRect(px, pipe[1] + pipeGap, px + pipeWidth, getHeight() - 30, pipePaint);
                // Pipe cap bottom
                canvas.drawRect(px - 5, pipe[1] + pipeGap, px + pipeWidth + 5, pipe[1] + pipeGap + 20, pipePaint);
            }

            // Draw accept button at end
            float btnX = targetX - scrollOffset;
            canvas.drawRoundRect(btnX, getHeight() / 2f - 45, btnX + 160, getHeight() / 2f + 45, 12, 12, btnPaint);
            textPaint.setTextSize(26);
            textPaint.setColor(Color.BLACK);
            canvas.drawText("Kabul et", btnX + 80, getHeight() / 2f + 10, textPaint);

            // Draw bird (circle with eye and beak)
            canvas.drawCircle(birdX + birdSize / 2, birdY + birdSize / 2, birdSize / 2, birdPaint);
            Paint eyePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            eyePaint.setColor(Color.BLACK);
            canvas.drawCircle(birdX + birdSize * 0.7f, birdY + birdSize * 0.3f, 5, eyePaint);
            Paint beakPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            beakPaint.setColor(Color.parseColor("#FF9800"));
            Path beak = new Path();
            beak.moveTo(birdX + birdSize, birdY + birdSize * 0.45f);
            beak.lineTo(birdX + birdSize + 15, birdY + birdSize * 0.5f);
            beak.lineTo(birdX + birdSize, birdY + birdSize * 0.6f);
            beak.close();
            canvas.drawPath(beak, beakPaint);

            // Countdown overlay
            if (countdownActive) {
                // Semi-transparent overlay
                Paint overlay = new Paint();
                overlay.setColor(Color.argb(150, 0, 0, 0));
                canvas.drawRect(0, 0, getWidth(), getHeight(), overlay);

                String text = countdownValue > 0 ? String.valueOf(countdownValue) : "BAŞLA!";
                if (countdownValue == 0) countdownPaint.setTextSize(130);
                else countdownPaint.setTextSize(200);
                canvas.drawText(text, getWidth() / 2f, getHeight() / 2f, countdownPaint);

                // Instructions
                textPaint.setTextSize(40);
                textPaint.setColor(Color.WHITE);
                canvas.drawText("Ekrana dokunarak uç!", getWidth() / 2f, getHeight() / 2f + 90, textPaint);
                canvas.drawText("Engellerin arasından geç!", getWidth() / 2f, getHeight() / 2f + 140, textPaint);
            }

            if (gameWon) {
                countdownPaint.setTextSize(60);
                countdownPaint.setColor(Color.GREEN);
                canvas.drawText("BAŞARILI! ✓", getWidth() / 2f, getHeight() / 2f, countdownPaint);
                countdownPaint.setColor(Color.WHITE);
            }

            if (!gameRunning && !countdownActive && !gameWon) {
                countdownPaint.setTextSize(50);
                countdownPaint.setColor(Color.RED);
                canvas.drawText("ÇARPTIN! ✗", getWidth() / 2f, getHeight() / 2f, countdownPaint);
                countdownPaint.setColor(Color.WHITE);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN && gameRunning) {
                birdVelocity = jumpForce;
            }
            return true;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            setupLevel(w, h);
        }
    }
}
