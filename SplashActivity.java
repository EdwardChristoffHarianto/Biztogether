package com.example.biztogether;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.OvershootInterpolator;

public class SplashActivity extends LifecycleActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean routed;
    private final Runnable autoRoute = this::openNextScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        new DatabaseHelper(this).seedDemoDataIfEmpty();

        handler.postDelayed(autoRoute, 1500);
        findViewById(R.id.splashGetStarted).setOnClickListener(view -> openNextScreen());

        View logo = findViewById(R.id.splashLogo);
        View title = findViewById(R.id.splashTitle);
        if (logo != null) {
            logo.setAlpha(0f);
            logo.setScaleX(0.85f);
            logo.setScaleY(0.85f);
            logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(500)
                    .setInterpolator(new OvershootInterpolator()).start();
        }
        if (title != null) {
            title.setAlpha(0f);
            title.setTranslationY(16);
            title.animate().alpha(1f).translationY(0).setStartDelay(350).setDuration(350).start();
        }
        View subtitle = findViewById(R.id.splashSubtitle);
        if (subtitle != null) {
            subtitle.setAlpha(0f);
            subtitle.setTranslationY(16);
            subtitle.animate().alpha(1f).translationY(0).setStartDelay(430).setDuration(350).start();
        }
    }

    private void openNextScreen() {
        if (routed || isFinishing()) {
            return;
        }
        routed = true;
        handler.removeCallbacks(autoRoute);
        SessionManager session = new SessionManager(this);
        Class<?> destination = !session.isSignedIn() ? LoginActivity.class
                : session.getActiveWorkspaceId() > 0
                ? DashboardActivity.class : WorkspaceActivity.class;
        Intent intent = new Intent(SplashActivity.this, destination);
        AnimationUtils.startSplashTransition(this, intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(autoRoute);
        super.onDestroy();
    }
}
