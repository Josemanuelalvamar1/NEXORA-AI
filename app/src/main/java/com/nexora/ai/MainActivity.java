package com.nexora.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout pantalla = new LinearLayout(this);
        pantalla.setOrientation(LinearLayout.VERTICAL);
        pantalla.setGravity(Gravity.CENTER);
        pantalla.setPadding(35, 35, 35, 35);
        pantalla.setBackgroundColor(Color.rgb(5, 10, 25));

        TextView titulo = new TextView(this);
        titulo.setText("NEXORA");
        titulo.setTextSize(42);
        titulo.setTextColor(Color.rgb(0, 220, 255));
        titulo.setTypeface(Typeface.DEFAULT_BOLD);
        titulo.setGravity(Gravity.CENTER);

        TextView subtitulo = new TextView(this);
        subtitulo.setText("INTELLIGENCE SYSTEM");
        subtitulo.setTextSize(13);
        subtitulo.setTextColor(Color.WHITE);
        subtitulo.setGravity(Gravity.CENTER);

        TextView estado = new TextView(this);
        estado.setText("\n● SISTEMA PREPARADO\n\nTu asistente personal");
        estado.setTextSize(17);
        estado.setTextColor(Color.WHITE);
        estado.setGravity(Gravity.CENTER);

        Button hablar = new Button(this);
        hablar.setText("ACTIVAR NEXORA");
        hablar.setTextSize(17);

        hablar.setOnClickListener(v -> {
            estado.setText("\n● NEXORA ACTIVADA\n\nSistema iniciado");
            hablar.setText("NEXORA ACTIVADA");
            Toast.makeText(this, "NEXORA está activa", Toast.LENGTH_LONG).show();
        });

        pantalla.addView(titulo);
        pantalla.addView(subtitulo);
        pantalla.addView(estado);

        LinearLayout.LayoutParams parametros =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 140);

        parametros.setMargins(20, 70, 20, 20);
        pantalla.addView(hablar, parametros);

        setContentView(pantalla);
    }
}

