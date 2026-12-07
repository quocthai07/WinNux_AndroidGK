package com.example.kiemtra.mortgage;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kiemtra.R;


public class MortgageInputActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mortgage_input);
        updateView();
    }
    public void updateView(){
        Mortgage mortgage = MortgageActivity.mortgage;
        if(mortgage.getYears() == 10){
            RadioButton rb10 = (RadioButton) findViewById(R.id.ten);
            rb10.setChecked(true);
        }else if(mortgage.getYears() == 15){
            RadioButton rb15 = (RadioButton) findViewById(R.id.fifteen);
            rb15.setChecked(true);
        }else{
            RadioButton rb30 = findViewById(R.id.thirty);
            rb30.setChecked(true);
        }
        EditText amountET = findViewById(R.id.data_amount);
        amountET.setText(String.valueOf(mortgage.getAmount()));

        EditText rateET = findViewById(R.id.data_rate);
        rateET.setText(String.valueOf(mortgage.getRate()));
    }
    public void updateMortgageObject(){
        Mortgage mortgage = MortgageActivity.mortgage;
        RadioButton rb10 = (RadioButton) findViewById(R.id.ten);
        RadioButton rb15 = (RadioButton) findViewById(R.id.fifteen);
        int years = 30;
        if(rb10.isChecked()){
            years = 10;
        }else if(rb15.isChecked()){
            years = 15;
        }
        mortgage.setYears(years);
        EditText amountET = (EditText) findViewById(R.id.data_amount);
        String amountStr = amountET.getText().toString();
        EditText rateET = (EditText) findViewById(R.id.data_rate);
        String rateStr = rateET.getText().toString();
        try {
            float amount = Float.parseFloat(amountStr);
            mortgage.setAmount(amount);
            float rate = Float.parseFloat(rateStr);
            mortgage.setRate(rate);
        } catch (NumberFormatException nfe) {
            mortgage.setAmount(100000.0f);
            mortgage.setRate(0.035f);
        }
        mortgage.setPreference(this);
    }
    public void done(View view){
        updateMortgageObject();
        this.finish();
        overridePendingTransition(R.anim.fade_in_and_scale, 0);
    }
}
