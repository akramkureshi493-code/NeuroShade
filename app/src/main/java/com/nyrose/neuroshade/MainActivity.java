package com.nyrose.neuroshade;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final int OVERLAY_PERMISSION_REQ = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnToggle = findViewById(R.id.btnToggle);
        SeekBar seekSharpness = findViewById(R.id.seekSharpness);
        SeekBar seekLighting = findViewById(R.id.seekLighting);
        TextView txtStatus = findViewById(R.id.txtStatus);

        seekSharpness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                OverlayShaderService.contrastBoost = progress / 100f;
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekLighting.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                OverlayShaderService.neuralWarmth = progress / 100f;
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnToggle.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, OVERLAY_PERMISSION_REQ);
                Toast.makeText(this, "Grant Display Over Other Apps permission", Toast.LENGTH_LONG).show();
            } else {
                if (!OverlayShaderService.isRunning) {
                    startService(new Intent(this, OverlayShaderService.class));
                    txtStatus.setText("Status: NeuroShade Active");
                    btnToggle.setText("Stop NeuroShade");
                } else {
                    stopService(new Intent(this, OverlayShaderService.class));
                    txtStatus.setText("Status: Stopped");
                    btnToggle.setText("Start NeuroShade");
                }
            }
        });
    }
}
