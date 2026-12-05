package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.inicio);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        VisualHelper.instalarToque(findViewById(R.id.main));
        Button comecar = findViewById(R.id.button);
        comecar.setOnClickListener(v -> { startActivity(new Intent(this, MainActivity2.class)); overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); });

        // só anima quando a tela abre de verdade (não ao trocar o tema, que recria a tela)
        if (savedInstanceState == null) {
            animarEntrada(findViewById(R.id.imgLogo), findViewById(R.id.blocoTitulo),
                    findViewById(R.id.txtLema), comecar);
        }
    }

    /** Cada elemento aparece com fade e sobe um pouco, um depois do outro. */
    private void animarEntrada(View... ordem) {
        float desloc = 24 * getResources().getDisplayMetrics().density;
        for (int i = 0; i < ordem.length; i++) {
            View v = ordem[i];
            v.setAlpha(0f);
            v.setTranslationY(desloc);
            v.setScaleX(0.92f);
            v.setScaleY(0.92f);
            v.animate()
                    .alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                    .setStartDelay(150L * i)
                    .setDuration(500)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }
}
