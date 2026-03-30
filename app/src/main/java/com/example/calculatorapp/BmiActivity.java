package com.example.calculatorapp;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

public class BmiActivity extends AppCompatActivity {

    private TextView tvWeightValue, tvHeightValue, tvWeightUnit, tvHeightUnit;
    private TextView tvBmiScore, tvBmiCategory;
    private View layoutKeypad, layoutResultCard;
    private TextView currentFocus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bmi);

        initViews(); //anh xa view cho ranh tay lam tiep
        setFocus(tvWeightValue); // mac dinh vao la chon o can nang luon
        setupKeypad();
        setupFunctionKeys();

        // su kien click cho may cai nut bam lui bam toi
        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); //tat man hinh bmi quay ve app chinh
            }
        });

        findViewById(R.id.area_input_weight).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setFocus(tvWeightValue); //bam vao vung can nang thi forcus vo de go phim
            }
        });

        findViewById(R.id.area_input_height).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setFocus(tvHeightValue); //tuong tu cho phan chieu cao ne
            }
        });

        findViewById(R.id.btn_weight_unit_picker).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //goi cai dialog botom sheet len chon don vi nhe
                showUnitDialog("Cân nặng", new String[]{"Kilôgam", "Cân Anh"}, tvWeightUnit);
            }
        });

        findViewById(R.id.btn_height_unit_picker).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showUnitDialog("Chiều cao", new String[]{"Xentimét", "Mét"}, tvHeightUnit);
            }
        });
    }

    private void initViews() {
        //tim may cai id tren layout r vut vo day
        tvWeightValue = findViewById(R.id.tv_weight_value);
        tvHeightValue = findViewById(R.id.tv_height_value);
        tvWeightUnit = findViewById(R.id.tv_weight_unit);
        tvHeightUnit = findViewById(R.id.tv_height_unit);
        layoutKeypad = findViewById(R.id.layout_keypad);
        layoutResultCard = findViewById(R.id.layout_result_card);
        tvBmiScore = findViewById(R.id.tv_bmi_score);
        tvBmiCategory = findViewById(R.id.tv_bmi_category);
    }

    private void setFocus(TextView target) {
        currentFocus = target; //luu lai cai o dang nhap hien tai
        tvWeightValue.setTextColor(Color.BLACK);
        tvHeightValue.setTextColor(Color.BLACK);
        //doi mau cam cho cai the dang chon de ng dung nhan biet dc nha
        target.setTextColor(ContextCompat.getColor(this, R.color.calc_orange));

        // khi bam vao o nhap: hien ban phim ao len de go, an cai the ket qua cu di
        layoutKeypad.setVisibility(View.VISIBLE);
        layoutResultCard.setVisibility(View.GONE);
    }

    private void setupKeypad() {
        GridLayout grid = findViewById(R.id.grid_numbers);
        //lap cai grid ra r bat su kien tung nut 1 cho mau
        for (int i = 0; i < grid.getChildCount(); i++) {
            View v = grid.getChildAt(i);
            if (v instanceof MaterialButton) {
                v.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        String val = ((MaterialButton) view).getText().toString();
                        String current = currentFocus.getText().toString(); //lay text trong the dang focus ra

                        if (val.equals(",")) {
                            //neu la phay thi ko cho go nhieu dau phay lien tiep
                            if (!current.contains(",")) currentFocus.append(",");
                        } else {
                            //neu la so thi cu pat vo sau lung thoi, nho check so 0 o dau cho chuan muc
                            currentFocus.setText(current.equals("0") ? val : current + val);
                        }
                    }
                });
            }
        }
    }

    private void setupFunctionKeys() {
        findViewById(R.id.btn_ac).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //bam AC thi set ve 0 het, don dep sach se cho gon nha
                tvWeightValue.setText("0");
                tvHeightValue.setText("0");
                setFocus(tvWeightValue);
            }
        });

        findViewById(R.id.btn_del).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String s = currentFocus.getText().toString();
                //xoa lui ki tu cuoi cung di, con 1 cai xoa nx thi set ve 0 lien
                currentFocus.setText(s.length() > 1 ? s.substring(0, s.length() - 1) : "0");
            }
        });

        findViewById(R.id.btn_go).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBMI(); //bam nut go cai la goi ham di tinh bmi luon cho khoe
            }
        });
    }

    private void showUnitDialog(String title, final String[] units, final TextView target) {
        //lam bien len dialog tu duoi bottom len
        final BottomSheetDialog dialog = new BottomSheetDialog(this);
        View v = getLayoutInflater().inflate(R.layout.layout_unit_selector, null); //bom vao cai layout pick don vi

        ((TextView) v.findViewById(R.id.tv_dialog_title)).setText(title);
        TextView opt1 = v.findViewById(R.id.option_kg);
        TextView opt2 = v.findViewById(R.id.option_lb);
        opt1.setText(units[0]);
        opt2.setText(units[1]);

        opt1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                target.setText(units[0]); //gan don vi roi tat cai bang di
                dialog.dismiss();
            }
        });

        opt2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                target.setText(units[1]); //tuong tu cho option 2
                dialog.dismiss();
            }
        });

        v.findViewById(R.id.btn_cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss(); //huy thi dong mat thoi chang lam chi
            }
        });

        dialog.setContentView(v);
        dialog.show(); //goi de no hien len r moi pick dc
    }

    private void calculateBMI() {
        try {
            //doi dau phay sang kieu cham de cho java no hieu, parse double kieu nay k bi vang app ne
            double w = Double.parseDouble(tvWeightValue.getText().toString().replace(",", "."));
            double h = Double.parseDouble(tvHeightValue.getText().toString().replace(",", "."));

            //quy doi tat ca ra he SI de bo vo cong thuc cho de
            if (tvWeightUnit.getText().equals("Cân Anh")) w *= 0.453592;
            if (tvHeightUnit.getText().equals("Xentimét")) h /= 100;
            if (h <= 0) return; //chong truong hop chia cho 0 r chet cmn app

            double bmi = w / (h * h); //cong thuc la w chia cho h binh phuong thoi ma
            tvBmiScore.setText(String.format("%.1f", bmi)); //lam tron kieu 1 chu so thap phan cho dep mat

            //phan loai r doi mau cho ng ta biet tinh trang co the ntn ne
            if (bmi < 18.5) {
                tvBmiCategory.setText("Thiếu cân");
                tvBmiScore.setTextColor(Color.BLUE);
            }
            else if (bmi < 25) {
                tvBmiCategory.setText("Bình thường");
                tvBmiScore.setTextColor(Color.GREEN);
            }
            else {
                tvBmiCategory.setText("Thừa cân");
                tvBmiScore.setTextColor(Color.RED);
            }

            //hien thi mang ket qua, giau cai ban phim di cho do rối mat
            layoutKeypad.setVisibility(View.GONE);
            layoutResultCard.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            //try catch neu parse double k ra kieu so thi vao day the nao cux xuat thong bao ne
            Toast.makeText(this, "Lỗi nhập liệu", Toast.LENGTH_SHORT).show();
        }
    }
}