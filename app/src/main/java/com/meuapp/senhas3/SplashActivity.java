package com.meuapp.senhas3;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.VideoView;
import android.widget.Toast;

public class SplashActivity extends Activity {
    VideoView videoView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        videoView = findViewById(R.id.videoView);
        
        // Carrega o vídeo da pasta raw
        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.abertura);
        videoView.setVideoURI(videoUri);
        
        videoView.setOnPreparedListener(mp -> {
            mp.setLooping(false);
            videoView.start();
        });
        
        videoView.setOnCompletionListener(mp -> {
            // Quando o vídeo terminar, vai para a tela de login
            irParaLogin();
        });
        
        // Clique na tela pula o vídeo
        videoView.setOnClickListener(v -> irParaLogin());
    }
    
    private void irParaLogin() {
        startActivity(new Intent(this, ActivityLogin.class));
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (videoView != null && videoView.isPlaying()) {
            videoView.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (videoView != null) {
            videoView.stopPlayback();
        }
    }
}
