package com.example.memorina;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Interpolator;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int PAIRS_COUNT = 8;

    private GridLayout cardsContainer;
    private TextView statusText;

    private Button[] cardButtons;

    private Button openedCard1;
    private Button openedCard2;

    private boolean isBusy = false;
    private int pairsCount = 0;

    private final int CARD_BACK = R.drawable.card_back;

    private final int[] CARD_FACES = {
            R.drawable.card_1, R.drawable.card_2, R.drawable.card_3, R.drawable.card_4,
            R.drawable.card_5, R.drawable.card_6, R.drawable.card_7, R.drawable.card_8
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        cardsContainer = findViewById(R.id.grid_layout);
        statusText = findViewById(R.id.text);

        Button restartButton = findViewById(R.id.btn_restart);
        restartButton.setOnClickListener(v -> newGame());

        newGame();
    }

    private void newGame() {
        pairsCount = 0;
        openedCard1 = null;
        openedCard2 = null;
        isBusy = false;

        statusText.setText("Ищите пары!");

        cardsContainer.removeAllViews();

        int pairs = CARD_FACES.length;
        int totalCards = pairs * 2;
        cardButtons = new Button[totalCards];

        List<Integer> faces = new ArrayList<>();
        for (int i = 0; i < pairs; i++) {
            faces.add(CARD_FACES[i]);
            faces.add(CARD_FACES[i]);
        }
        Collections.shuffle(faces);

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int fullWidth = screenWidth - dpToPx(40);
        int cardWidth = (fullWidth / 4) - dpToPx(12);
        int margin = dpToPx(5);

        for (int i = 0; i < totalCards; i++) {
            Button card = new Button(this);
            card.setBackgroundResource(CARD_BACK);
            card.setTag(faces.get(i));

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = cardWidth;
            params.height = cardWidth + cardWidth / 3;
            params.setMargins(margin, margin, margin, margin);

            card.setLayoutParams(params);

            card.setOnClickListener(v -> onCardClick((Button) v));

            cardButtons[i] = card;
            cardsContainer.addView(card);
        }
    }

    private void onCardClick(Button card) {
        if (isBusy || card.getVisibility() != View.VISIBLE) {
            return;
        }

        if (card == openedCard1) {
            return;
        }

        int faceId = (int) card.getTag();

        if (openedCard1 == null) {
            openedCard1 = card;
            flipCard(openedCard1, faceId, null);
        } else {
            openedCard2 = card;
            isBusy = true;
            flipCard(openedCard2, faceId, this::compareOpenedCards);
        }
    }

    private void compareOpenedCards() {
        if (openedCard1 == null || openedCard2 == null) {
            reset();
            return;
        }

        int id1 = (int) openedCard1.getTag();
        int id2 = (int) openedCard2.getTag();

        if (id1 == id2) {
            pairsCount++;

            Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(() -> {
                removeCard(openedCard1);
                removeCard(openedCard2);
                reset();

                if (pairsCount == PAIRS_COUNT) {
                    statusText.setText("ПОБЕДА!");
                }
            }, 500);
        } else {
            Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(() -> {
                flipCard(openedCard1, CARD_BACK, null);
                flipCard(openedCard2, CARD_BACK, this::reset);
            }, 1000);
        }
    }

    private void removeCard(View cardView) {
        cardView.animate()
                .alpha(0f)
                .scaleX(0.5f)
                .scaleY(0.5f)
                .setDuration(200)
                .withEndAction(() -> cardView.setVisibility(View.INVISIBLE))
                .start();
    }

    private void reset() {
        isBusy = false;
        openedCard1 = null;
        openedCard2 = null;
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()
        );
    }

    private void flipCard(final View view, final int newBackgroundId, final Runnable endAction) {
        final int duration = 150;
        final Interpolator interpolator = new AccelerateDecelerateInterpolator();

        view.animate()
                .scaleX(0f)
                .setDuration(duration)
                .setInterpolator(interpolator)
                .withEndAction(() -> {
                    view.setBackgroundResource(newBackgroundId);

                    view.animate()
                            .scaleX(1f)
                            .setDuration(duration)
                            .setInterpolator(interpolator)
                            .withEndAction(() -> {
                                if (endAction != null) {
                                    endAction.run();
                                }
                            })
                            .start();
                })
                .start();
    }
}
