package com.example.calculatorapp;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        // nut quay ve may tinh chinh, bam cai tat cmn luon cai menu
        findViewById(R.id.mode_calc).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); //huy activity nay quay lai trag cu
            }
        });

        // 1. test click vo bmi hien thong bao thoi (ti nua bi de roi)
        findViewById(R.id.item_bmi).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MenuActivity.this, "Mở BMI", Toast.LENGTH_SHORT).show();
            }
        });

        // 2. click vo dien tich chua code nen de cai toast hien len choi thoi
        findViewById(R.id.item_area).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MenuActivity.this, "Mở Diện tích", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. tuong tu cho cai muc data xai do tam nha
        findViewById(R.id.item_data).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MenuActivity.this, "Mở Dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });


        // set de len cai onclick bmi o tren de no chuyen trag that su ne
        LinearLayout itemBmi = findViewById(R.id.item_bmi);

        itemBmi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // tao intent nhay sang man hinh BmiActivity phat 1
                android.content.Intent intent = new android.content.Intent(MenuActivity.this, BmiActivity.class);
                startActivity(intent);

                // xoa me no hieu ung chuyen trang ch mo len cai rụp đơ mat thoi gian doi lag may
                overridePendingTransition(0, 0);
            }
        });
    }
}