package com.efrain.textoaudio;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextToSpeech tts;
    private boolean listo = false;
    private EditText etTexto;
    private SeekBar sbVelocidad, sbTono;
    private TextView tvEstado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTexto = findViewById(R.id.etTexto);
        sbVelocidad = findViewById(R.id.sbVelocidad);
        sbTono = findViewById(R.id.sbTono);
        tvEstado = findViewById(R.id.tvEstado);
        Button btnHablar = findViewById(R.id.btnHablar);
        Button btnDetener = findViewById(R.id.btnDetener);
        Button btnGuardar = findViewById(R.id.btnGuardar);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(new Locale("es", "MX"));
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.getDefault());
                }
                listo = true;
                tvEstado.setText("Listo");
            } else {
                tvEstado.setText("No se pudo iniciar el motor de voz");
            }
        });

        btnHablar.setOnClickListener(v -> {
            String texto = etTexto.getText().toString().trim();
            if (!listo || texto.isEmpty()) {
                Toast.makeText(this, "Escribe un texto primero", Toast.LENGTH_SHORT).show();
                return;
            }
            aplicarAjustes();
            tts.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "lectura");
        });

        btnDetener.setOnClickListener(v -> {
            if (tts != null) tts.stop();
        });

        btnGuardar.setOnClickListener(v -> {
            String texto = etTexto.getText().toString().trim();
            if (!listo || texto.isEmpty()) {
                Toast.makeText(this, "Escribe un texto primero", Toast.LENGTH_SHORT).show();
                return;
            }
            aplicarAjustes();
            File carpeta = getExternalFilesDir(null);
            File archivo = new File(carpeta, "audio_" + System.currentTimeMillis() + ".wav");
            int r = tts.synthesizeToFile(texto, null, archivo, "guardar");
            tvEstado.setText(r == TextToSpeech.SUCCESS
                    ? "Guardado en: " + archivo.getAbsolutePath()
                    : "Error al guardar el audio");
        });
    }

    private void aplicarAjustes() {
        tts.setSpeechRate(Math.max(0.3f, sbVelocidad.getProgress() / 10f));
        tts.setPitch(Math.max(0.3f, sbTono.getProgress() / 10f));
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
