package com.example.kiemtra;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kiemtra.caro.CaroActivity;
import com.example.kiemtra.mortgage.MortgageActivity;
import com.example.kiemtra.tip.TipActivity;

/** Controller của màn hình chính: điều phối menu mở ba phân hệ. */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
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
        return super.onOptionsItemSelected(item);
    }
}
