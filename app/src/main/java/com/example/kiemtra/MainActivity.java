package com.example.kiemtra;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kiemtra.caro.CaroActivity;
import com.example.kiemtra.mortgage.MortgageActivity;
import com.example.kiemtra.tip.TipActivity;

/** Controller của màn hình chính: điều phối menu mở ba phân hệ. */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        boolean lightMode = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES;
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(lightMode);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(lightMode);
        setContentView(R.layout.activity_main);
        setSupportActionBar(findViewById(R.id.main_toolbar));
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        // Các lối tắt dùng cùng luồng điều hướng với Options Menu.
        findViewById(R.id.open_tip).setOnClickListener(view -> openFeature(R.id.action_tip));
        findViewById(R.id.open_caro).setOnClickListener(view -> openFeature(R.id.action_caro));
        findViewById(R.id.open_mortgage).setOnClickListener(view -> openFeature(R.id.action_mortgage));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (openFeature(item.getItemId())) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Mở Activity và giữ màn hình chính để Back quay lại tự nhiên. */
    private boolean openFeature(int id) {
        if (id == R.id.action_tip) {
            startActivity(new Intent(this, TipActivity.class));
            return true;
        } else if (id == R.id.action_caro) {
            startActivity(new Intent(this, CaroActivity.class));
            return true;
        } else if (id == R.id.action_mortgage) {
            startActivity(new Intent(this, MortgageActivity.class));
            return true;
        }
        return false;
    }
}
