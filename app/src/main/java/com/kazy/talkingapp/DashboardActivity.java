package com.kazy.talkingapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.widget.Toast;

import com.kazy.talkingapp.databinding.ActivityDashboardBinding;
import com.google.firebase.auth.FirebaseAuth;

import java.io.IOException;

public class DashboardActivity extends AppCompatActivity {

    private ActivityDashboardBinding binding;
    private FirebaseAuth mAuth;

    private static final int REQUEST_RECORD_AUDIO = 101;
    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;

    private String audioFilePath;

    private boolean isRecording = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        // FIXED: Use correct path to avoid silent audio
        audioFilePath = getExternalFilesDir(null).getAbsolutePath() + "/voice_repeat.3gp";

        binding.btnTalk.setOnClickListener(v -> handleTalkButton());
        binding.btnLogout.setOnClickListener(v -> logout());
    }

    private void handleTalkButton() {

        if (!hasMicPermission()) {
            requestMicPermission();
            return;
        }

        if (!isRecording) {
            startRecording();
        } else {
            stopRecording();
            playRecording();
        }
    }

    private boolean hasMicPermission() {
        return ContextCompat.checkSelfPermission(
                this, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestMicPermission() {
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.RECORD_AUDIO},
                REQUEST_RECORD_AUDIO
        );
    }

    private void startRecording() {
        try {
            if (mediaRecorder != null) mediaRecorder.release();

            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

            mediaRecorder.setOutputFile(audioFilePath);
            mediaRecorder.prepare();
            mediaRecorder.start();

            isRecording = true;
            binding.btnTalk.setText("STOP");
            binding.tvStatus.setText("Recording... 🎤");

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Recording failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void stopRecording() {
        try {
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;

            isRecording = false;
            binding.btnTalk.setText("TALK");
            binding.tvStatus.setText("Playing back... 🔊");

        } catch (Exception e) {
            Toast.makeText(this, "Error stopping: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void playRecording() {
        try {
            if (mediaPlayer != null) mediaPlayer.release();

            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(audioFilePath);
            mediaPlayer.prepare();
            mediaPlayer.start();

            mediaPlayer.setOnCompletionListener(mp ->
                    binding.tvStatus.setText("Ready to listen 🎧")
            );

        } catch (IOException e) {
            Toast.makeText(this, "Playback failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void logout() {
        mAuth.signOut();
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_RECORD_AUDIO) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startRecording();
            } else {
                Toast.makeText(this, "Microphone permission required", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
