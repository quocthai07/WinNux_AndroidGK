package com.example.kiemtra.mortgage;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kiemtra.R;


import java.util.Locale;

public class MortgageActivity extends AppCompatActivity {

    public static Mortgage mortgage;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mortgage = new Mortgage(this);
        setContentView(R.layout.activity_mortgage);
    }
    protected void onStart(){
        super.onStart();
        updateView();
    }
    public void modifyData(View data){
        Intent intent = new Intent(this, MortgageInputActivity.class);
        this.startActivity(intent);
        overridePendingTransition(R.anim.slide_from_left, 0);
    }
    public void updateView(){
        TextView amountTV = findViewById(R.id.amount);
        amountTV.setText(mortgage.getFormattedAmount());

        TextView yearsTV = findViewById(R.id.years);
        yearsTV.setText(String.valueOf(mortgage.getYears()));

        TextView rateTV = findViewById(R.id.rate);
        rateTV.setText(String.format(Locale.US, "%.2f%%", 100 * mortgage.getRate()));

        TextView monthlyTV = findViewById(R.id.payment);
        monthlyTV.setText(mortgage.formattedMonthlyPayment());

        TextView totalTV = findViewById(R.id.total);
        totalTV.setText(mortgage.fomattedTotalPayment());
    }

}
