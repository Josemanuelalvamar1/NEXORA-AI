package com.nexora.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.speech.tts.TextToSpeech;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.*;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    LinearLayout mensajes;
    EditText entrada;
    TextView estado;
    TextToSpeech voz;
    boolean vozLista = false;
    String vozPendiente = null;

    ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        voz = new TextToSpeech(this, resultado -> {
            if (resultado == TextToSpeech.SUCCESS) {
                int idioma = voz.setLanguage(new Locale("es", "ES"));
                if (voz.getVoices() != null) {
                    for (android.speech.tts.Voice v : voz.getVoices()) {
                        String nombre = v.getName().toLowerCase();
                        if (v.getLocale().equals(new Locale("es", "ES")) &&
                            (nombre.contains("female") || nombre.contains("eef") || nombre.contains("woman"))) {
                            voz.setVoice(v);
                            break;
                        }
                    }
                }
                voz.setSpeechRate(1.15f);

                if (idioma != TextToSpeech.LANG_MISSING_DATA &&
                    idioma != TextToSpeech.LANG_NOT_SUPPORTED) {
                    vozLista = true;

                    if (vozPendiente != null) {
                        hablar(vozPendiente);
                        vozPendiente = null;
                    }
                }
            }
        });

        LinearLayout pantalla = new LinearLayout(this);
        pantalla.setOrientation(1);
        pantalla.setPadding(25, 25, 25, 25);
        pantalla.setBackgroundColor(Color.rgb(5, 10, 25));

        TextView titulo = new TextView(this);
        titulo.setText("NEXORA AI");
        titulo.setTextSize(34);
        titulo.setTextColor(Color.CYAN);
        titulo.setGravity(Gravity.CENTER);

        estado = new TextView(this);
        estado.setText("SISTEMA PREPARADO");
        estado.setTextColor(Color.WHITE);
        estado.setGravity(Gravity.CENTER);

        Button activar = new Button(this);
        activar.setText("ACTIVAR NEXORA");

        ScrollView scroll = new ScrollView(this);
        mensajes = new LinearLayout(this);
        mensajes.setOrientation(1);
        scroll.addView(mensajes);

        entrada = new EditText(this);
        entrada.setHint("Escribe a Nexora...");
        entrada.setBackgroundColor(Color.rgb(15, 25, 45));
        entrada.setPadding(16, 14, 16, 14);
        entrada.setTextColor(Color.WHITE);
        entrada.setHintTextColor(Color.GRAY);

        Button enviar = new Button(this);
        enviar.setText("ENVIAR");

        pantalla.addView(titulo);
        pantalla.addView(estado);
        pantalla.addView(activar);
        pantalla.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));
        pantalla.addView(entrada);
        pantalla.addView(enviar);

        setContentView(pantalla);

        activar.setOnClickListener(v -> {
            estado.setText("CONECTANDO CON QWEN3...");
            enviarMensaje("Hola Nexora, preséntate.");
        });

        enviar.setOnClickListener(v -> {
            String texto = entrada.getText().toString().trim();
            if (!texto.isEmpty()) {
                entrada.setText("");
                enviarMensaje(texto);
            }
        });
    }

    void hablar(String texto) {
        if (vozLista && voz != null) {
            String limpio = texto.replaceAll("(?i)NEXORA", "Neksora")
                    .replace("*", "").replace("#", "")
                    .replace("_", "").replace("`", "");
            voz.speak(limpio, TextToSpeech.QUEUE_FLUSH, null,
                "nexora_respuesta");
        } else {
            vozPendiente = texto;
        }
    }

    void mostrar(String texto, int color) {
        TextView linea = new TextView(this);
        linea.setText(texto);
        linea.setTextColor(color);
        linea.setTextSize(16);
        linea.setPadding(8, 12, 8, 12);
        mensajes.addView(linea);
    }

    void enviarMensaje(String texto) {
        mostrar("TÚ: " + texto, Color.CYAN);
        estado.setText("NEXORA ESTÁ PENSANDO...");

        executor.execute(() -> {
            try {
                URL url = new URL("http://127.0.0.1:8081/chat");
                HttpURLConnection conexion =
                    (HttpURLConnection) url.openConnection();

                conexion.setRequestMethod("POST");
                conexion.setConnectTimeout(10000);
                conexion.setReadTimeout(190000);
                conexion.setDoOutput(true);
                conexion.setRequestProperty(
                    "Content-Type", "application/json");

                JSONObject datos = new JSONObject();
                datos.put("message", texto);

                OutputStream salida = conexion.getOutputStream();
                salida.write(datos.toString().getBytes("UTF-8"));
                salida.close();

                InputStream respuesta = conexion.getInputStream();

                BufferedReader lector = new BufferedReader(
                    new InputStreamReader(respuesta, "UTF-8"));

                StringBuilder resultado = new StringBuilder();
                String linea;

                while ((linea = lector.readLine()) != null) {
                    resultado.append(linea);
                }

                lector.close();
                conexion.disconnect();

                JSONObject json =
                    new JSONObject(resultado.toString());

                String respuestaNexora = json.getString("response");

                runOnUiThread(() -> {
                    mostrar("NEXORA: " + respuestaNexora, Color.WHITE);
                    estado.setText("NEXORA CONECTADA");
                    hablar(respuestaNexora);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    estado.setText("ERROR DE CONEXIÓN");
                    mostrar("ERROR: " + e.getMessage(), Color.RED);
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (voz != null) {
            voz.stop();
            voz.shutdown();
        }
        executor.shutdownNow();
        super.onDestroy();
    }
}
