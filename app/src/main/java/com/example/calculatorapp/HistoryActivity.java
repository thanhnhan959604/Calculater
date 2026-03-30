package com.example.calculatorapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    private HistoryDatabaseHelper dbHelper;
    private TextView tvHistory;
    private ScrollView scrollHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        //anh xa may cai view ben layout sang thoi
        dbHelper = new HistoryDatabaseHelper(this);
        tvHistory = findViewById(R.id.tv_full_history);
        scrollHistory = findViewById(R.id.scroll_history);

        //load du lieu that tu trong db len cai nay quan chong ne
        loadHistory();

        //nut back lai cai app chinh cho khoe
        ImageButton btnBack = findViewById(R.id.btn_back_history);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); //bam thi tat activity hien tai luon
            }
        });

        //nut thung rac bam phat la xoa sach se database r load lai cho rong
        ImageButton btnClear = findViewById(R.id.btn_clear_history);
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dbHelper.deleteAllHistory(); // goi ham nay de xoa sach trong kho ne
                loadHistory();               // load lai cai view chu k thoi no van hien cai cu
            }
        });
    }

    //ham phu de load data vs tu dong cuong cai view xuong duoi cung lun
    private void loadHistory() {
        String data = dbHelper.getAllHistoryAsString(); //lay full chuoi strig tu db
        if (data.isEmpty()) {
            tvHistory.setText("Chưa có lịch sử tính toán"); //rong thi set doan text mac dinh v
        } else {
            tvHistory.setText(data);
            //cuong xun duoi cung de xem dc cai bieu thuc moi nhat vua tinh do
            scrollHistory.post(new Runnable() {
                @Override
                public void run() {
                    scrollHistory.fullScroll(View.FOCUS_DOWN);
                }
            });
        }
    }
}