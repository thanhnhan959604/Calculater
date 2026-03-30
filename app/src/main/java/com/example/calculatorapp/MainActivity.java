package com.example.calculatorapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.ScrollingMovementMethod;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private HistoryDatabaseHelper dbHelper;
    private TextView tvHistory;
    private EditText tvResult;
    private View layoutSciTop, layoutSciLeft;
    private View btnEqual, btnConfirmEdit;

    private String input = ""; //luu bieu thuc hien tai dang nhap

    private String resulf = ""; //luu ket qu tinh tam thoi / cuoi cung
    private boolean isCalculated = false; // flat danh dau da bam ban hay chua
    private String lastExpression = "";
    private boolean isRadian = false; //trang thai cua che do luong giac

    private List<String> tokens = new ArrayList<>();
    private int selectedTokenIndex = -1; //vi tri cua thanh phan dang chon tren man hinh
    private boolean isEditingToken = false; //flat danh dau co dang o che do sua hay khong

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        dbHelper = new HistoryDatabaseHelper(this);

        initViews();
        setupWindow(); //ham lam giao dien
        setupClickListeners(); //goi may cai lang nghe click nut bam
    }

    private void initViews() {
        tvHistory = findViewById(R.id.tvHistory);
        tvResult = findViewById(R.id.tvResult);
        layoutSciTop = findViewById(R.id.layout_sci_top);
        layoutSciLeft = findViewById(R.id.layout_sci_left);
        btnEqual = findViewById(R.id.btn_equal);
        btnConfirmEdit = findViewById(R.id.btn_confirm_edit);

        tvHistory.setMovementMethod(new ScrollingMovementMethod()); //bat che do cuong cho textview lich su
        setupEditTextFocus(); //ngan chan ban phim ao cua android hien len
    }

    private void setupEditTextFocus() {
        tvResult.setShowSoftInputOnFocus(false); // ngan khong cho xai ban phim ao
        tvResult.setCursorVisible(false); //an luon con tro chuot
        tvResult.setTextIsSelectable(false);
        tvResult.setLongClickable(false); //cam nhan giu
        tvResult.setCustomSelectionActionModeCallback(new ActionMode.Callback() {
            public boolean onCreateActionMode(ActionMode m, Menu menu) {
                return false;
            }

            public boolean onPrepareActionMode(ActionMode m, Menu menu) {
                return false;
            }

            public boolean onActionItemClicked(ActionMode m, MenuItem item) {
                return false;
            }

            public void onDestroyActionMode(ActionMode m) {
            }
        });

        //xu lý thao tác chạm
        tvResult.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                //cấm khi keo chỉ xử lý khi tahr tay ra
                if (event.getAction() != MotionEvent.ACTION_UP) return false;
                //cấm khi đanng ở chế độ khoa học, đã bấm bằng và iput rỗng
                if (isSciMode() || isCalculated || input.isEmpty()) return false;
                handleTapOnResult(event.getX());
                return true;
            }

        });
    }

    private void setupWindow() {
        //cai dat mau me cho status bar sang len
        WindowInsetsControllerCompat ctrl = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        ctrl.setAppearanceLightStatusBars(true);
        getWindow().setStatusBarColor(Color.WHITE);
    }

    private void setupClickListeners() {
        setNumberClickListeners();
        setOperatorClickListeners();
        setupSpecialButtons();
        setupSwitchButton(); //nut chuyen qua lai che do
        setScientificClickListeners();

        //bam do icon luoi thi mo activity menu
        findViewById(R.id.mode_grid).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, MenuActivity.class));
            }
        });

        View btnHistory = findViewById(R.id.btn_open_history);
        if (btnHistory != null) {
            btnHistory.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, HistoryActivity.class));
                }
            });
        }
    }

    private void handleTapOnResult(float tapX) {
        Layout layout = tvResult.getLayout(); // lấy bản đồ trong tvResult
        int tapOffset = 0;//biến lưu giá trị index được chạm vào
        //tính toán vị trí index và gán cho tapOffset
        if (layout != null) {
            float x = tapX - tvResult.getTotalPaddingStart();
            //tức là lấy 1 dòng duy nhất thôi 2 dòng là lỗi vì chưa ử lý y
            tapOffset = layout.getOffsetForHorizontal(0, x);
        }

        //tách input thành từng token
        List<String> toks = TokenHelper.tokenize(input);

        //vị trí bắt đầu và kết thúc của token
        int cursor = 0, found = toks.size() - 1;

        for (int i = 0; i < toks.size(); i++) {
            int end = cursor + toks.get(i).length();
            //tim thay cho ng ta bam vao roi
            if (tapOffset >= cursor && tapOffset < end) { found = i; break; }
            cursor = end;
        }

        //neu dang sua chinh cai nay thi tat di cho khoe
        if (isEditingToken && selectedTokenIndex == found) {
            exitEditMode();
            return;
        }

        tokens = toks;
        selectedTokenIndex = found;
        isEditingToken = true; //bat flat dang o che do sua

        refreshDisplay(); //lam moi man hinh lai
        updateKeypadForToken(tokens.get(found)); //thay doi do mo may cai nut cho phu hop voi token
    }

    private void updateKeypadForToken(String token) {
        //kiem tra coi thang nay la so hay dau cong tru nhan chia
        boolean isNum = TokenHelper.isNumberToken(token);
        boolean isOp  = TokenHelper.isOperatorToken(token);

        int[] numIds = {R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4, R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9, R.id.btn_dot};
        int[] opIds4 = {R.id.btn_plus, R.id.btn_minus, R.id.btn_multiply, R.id.btn_divide};

        if (isNum) {
            //dang chon so thi lam sang so lên, lam mo may toan tu
            setButtonsAlpha(numIds, 1.0f, true);
            setButtonsAlpha(opIds4, 0.3f, false);
            setOneButtonAlpha(R.id.btn_percent, 1.0f, true);
            setOneButtonAlpha(R.id.btn_c,   0.3f, false);
            setOneButtonAlpha(R.id.btn_del, 1.0f, true);
        } else if (isOp) {
            //dang chon toan tu thi lam sang tuong tu v
            setButtonsAlpha(numIds, 0.3f, false);
            setButtonsAlpha(opIds4, 1.0f, true);
            setOneButtonAlpha(R.id.btn_percent, 0.3f, false);
            setOneButtonAlpha(R.id.btn_c,   0.3f, false);
            setOneButtonAlpha(R.id.btn_del, 0.3f, false);
        } else {
            //khong ro la gi thi lam mo het tru nut xoa thoi
            setButtonsAlpha(numIds, 0.3f, false);
            setButtonsAlpha(opIds4, 0.3f, false);
            setOneButtonAlpha(R.id.btn_percent, 0.3f, false);
            setOneButtonAlpha(R.id.btn_c,   0.3f, false);
            setOneButtonAlpha(R.id.btn_del, 1.0f, true);
        }
    }

    private void setButtonsAlpha(int[] ids, float alpha, boolean enabled) {
        //dung do lap for de xet may do mo cho do dai
        for (int id : ids) setOneButtonAlpha(id, alpha, enabled);
    }

    private void setOneButtonAlpha(int id, float alpha, boolean enabled) {
        try {
            View v = findViewById(id);
            if (v != null) {
                v.setAlpha(alpha);
                v.setEnabled(enabled);
            }
        } catch (Exception ignored) {} //k quan tam loi luon
    }

    private void resetAllButtons() {
        //tra tat ca cac nut bam ve trang thai binh thuong het
        int[] all = {R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4, R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9, R.id.btn_dot, R.id.btn_plus, R.id.btn_minus, R.id.btn_multiply, R.id.btn_divide, R.id.btn_percent, R.id.btn_c, R.id.btn_del};
        setButtonsAlpha(all, 1.0f, true);
    }

    private boolean isSciMode() {
        //check coi bang khoa hoc co dang hien hay ko thoi
        return layoutSciTop != null && layoutSciTop.getVisibility() == View.VISIBLE;
    }

    private void refreshDisplay() {
        if (input.isEmpty()) { tvResult.setText("0"); return; } //rong thi set so 0

        String displayResult = resulf.isEmpty() ? "" : "\n= " + resulf;
        String displayText   = input + displayResult;
        SpannableString sp   = new SpannableString(displayText); //xai cai nay de doi mau me text dc
        int exprLen = input.length();

        if (!isEditingToken || selectedTokenIndex < 0 || tokens.isEmpty()) {
            //ko dang sua thi hien nut bang, an nut v
            if (btnEqual != null) btnEqual.setVisibility(View.VISIBLE);
            if (btnConfirmEdit != null) btnConfirmEdit.setVisibility(View.GONE);

            sp.setSpan(new ForegroundColorSpan(Color.BLACK), 0, exprLen, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        } else {
            //dang o che do edit thi nguoc lai hien nut v
            if (btnEqual != null) btnEqual.setVisibility(View.GONE);
            if (btnConfirmEdit != null) btnConfirmEdit.setVisibility(View.VISIBLE);

            int start = TokenHelper.tokenStartPos(tokens, selectedTokenIndex);
            int end   = start + tokens.get(selectedTokenIndex).length();
            end = Math.min(end, exprLen);
            start = Math.min(start, exprLen);

            sp.setSpan(new ForegroundColorSpan(Color.BLACK), 0, exprLen, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (start < end) {
                //to mau xanh blue nen cho cai token dang chon vao
                sp.setSpan(new BackgroundColorSpan(Color.parseColor("#B3D4FF")), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }

        if (!resulf.isEmpty()) {
            //nhỏ cai size cua phan kq lai
            sp.setSpan(new RelativeSizeSpan(0.55f), exprLen, displayText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sp.setSpan(new ForegroundColorSpan(Color.parseColor("#757575")), exprLen, displayText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        tvResult.setText(sp); //set nguyen cuc sau khi mau me len
    }

    private void replaceSelectedToken(String newValue) {
        if (selectedTokenIndex < 0 || selectedTokenIndex >= tokens.size()) return;
        String current = tokens.get(selectedTokenIndex);

        //neu k phai so cung k phai dau thi thoi k lam chi het
        if (!TokenHelper.isNumberToken(current) && !TokenHelper.isOperatorToken(current)) return;

        String replacement;
        if (TokenHelper.isNumberToken(current) && TokenHelper.isNumberToken(newValue)) {
            //thay the kiem tra them so 0 truoc nha
            replacement = current.equals("0") ? newValue : current + newValue;
        } else if (TokenHelper.isOperatorToken(current) && TokenHelper.isOperatorToken(newValue)) {
            //doi phep tinh moi luon cho khoe r tinh lai
            tokens.set(selectedTokenIndex, newValue);
            rebuildInputFromTokens();
            calculateRealTime();
            return;
        } else return;

        tokens.set(selectedTokenIndex, replacement);
        rebuildInputFromTokens(); //dich lai may cai token ra thanh input string lai
        calculateRealTime();
    }

    private void rebuildInputFromTokens() {
        //noi chuoi tu mang token thanh input lai nhu ban dau
        StringBuilder sb = new StringBuilder();
        for (String t : tokens) sb.append(t);
        input = sb.toString();
    }

    private void deleteFromSelectedToken() {
        if (selectedTokenIndex < 0 || selectedTokenIndex >= tokens.size()) return;
        String current = tokens.get(selectedTokenIndex);

        if (TokenHelper.isNumberToken(current) && current.length() > 1) {
            //xoa bot 1 ki tu neu so dai
            tokens.set(selectedTokenIndex, current.substring(0, current.length() - 1));
        } else if (TokenHelper.isNumberToken(current)) {
            //con dung 1 chu so ma xoa nua thi set cmn ve 0
            tokens.set(selectedTokenIndex, "0");
        } else {
            //may cai toan tu hay k ro gi thi xoa luon token do di
            tokens.remove(selectedTokenIndex);
            if (tokens.isEmpty()) {
                exitEditMode();
                input = ""; resulf = "";
                tvResult.setText("0");
                return;
            }
            //lui lai 1 buoc neu index vuot do dai mang hien co
            if (selectedTokenIndex >= tokens.size()) selectedTokenIndex = tokens.size() - 1;
            updateKeypadForToken(tokens.get(selectedTokenIndex));
        }
        rebuildInputFromTokens();
        calculateRealTime();
    }

    private void exitEditMode() {
        //thoat khoi che do edit, reset may cai flat danh dau lai
        isEditingToken = false;
        selectedTokenIndex = -1;
        tokens.clear(); //xoa mang di cho nhe memory
        resetAllButtons();
        refreshDisplay();
    }

    private void setNumberClickListeners() {
        //gom nhom bat click cho nhanh vao
        int[] ids = {R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4, R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9, R.id.btn_dot};
        View.OnClickListener listener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String digit = ((Button) v).getText().toString();
                if (isEditingToken) { replaceSelectedToken(digit); return; } //dang sua thi vao day thay the
                if (isCalculated) { input = digit; isCalculated = false; } else { input += digit; } //bam xong nut ban roi thig reset iput moi
                calculateRealTime(); //tinh the luon khoi cho an ban
            }
        };
        for (int id : ids) findViewById(id).setOnClickListener(listener);
    }

    private void setOperatorClickListeners() {
        //lang nghe cac nut phep tinh thong thuong
        int[] ids = {R.id.btn_plus, R.id.btn_minus, R.id.btn_multiply, R.id.btn_divide, R.id.btn_percent};
        View.OnClickListener listener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String op = ((Button) v).getText().toString();
                if (isEditingToken) { replaceSelectedToken(op); return; }
                if (isCalculated) { input = resulf + op; isCalculated = false; calculateRealTime(); return; } //lay kq cu tinh luon phep moi
                if (input.isEmpty() && !op.equals("−")) return; //k cho go cong nhan chia truoc neu rong
                if (!input.isEmpty()) {
                    char last = input.charAt(input.length() - 1);
                    //chong loi bam nhieu phep tinh de len nhau, thi xoa cai cu lay phep moi
                    if (last == '+' || last == '−' || last == '×' || last == '÷') input = input.substring(0, input.length() - 1);
                }
                input += op;
                calculateRealTime();
            }
        };
        for (int id : ids) findViewById(id).setOnClickListener(listener);
    }

    private void calculateRealTime() {
        if (input.isEmpty()) { resulf = ""; refreshDisplay(); return; }

        String result = MathEvaluator.evaluate(input, isRadian); //tinh ngam trong ham math nay
        if (result.equals("Lỗi")) resulf = "Lỗi";
        else if (!result.isEmpty()) resulf = result.replace(".", ","); //doi dau de hien thi format tieng viet dung hon
        else resulf = "";

        refreshDisplay(); //tinh ra roi thi goi display cho no hien thoi
    }

    private void setupSpecialButtons() {
        Button btnC = findViewById(R.id.btn_c);
        Button btnDel = findViewById(R.id.btn_del);

        btnC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exitEditMode();
                input = ""; resulf = ""; isCalculated = false; //bam C thi don dep moi thu xach se
                tvResult.setText("0"); tvHistory.setText("");
            }
        });

        btnDel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isEditingToken) { deleteFromSelectedToken(); return; } //dang edit thi goi ham rieng de xoa
                if (isCalculated) { input = ""; resulf = ""; isCalculated = false; tvResult.setText("0"); return; }
                if (!input.isEmpty()) {
                    input = TokenHelper.smartDelete(input); //xoa thong minh theo tung block token r tinh lai
                    calculateRealTime();
                }
            }
        });

        if (btnEqual != null) {
            btnEqual.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (isEditingToken) exitEditMode(); //bam ban thi xac nhan luon k edit gi nua
                    if (!resulf.isEmpty() && !isCalculated) {
                        isCalculated = true; lastExpression = input; //luu lai cai input hien tai
                        refreshDisplay();
                        pushToHistory(); //day du lieu vao list lich su r save vo db luon
                    }
                }
            });
        }

        if (btnConfirmEdit != null) {
            btnConfirmEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    exitEditMode(); //bam dau V do xac nhan roi
                }
            });
        }
    }

    private void setupSwitchButton() {
        //setup may nut xoay lat mang hinh
        Button btnSwitch = findViewById(R.id.btn_rotate);
        Button btnSwitchSci = findViewById(R.id.btn_rotate_sci);
        Button btnE = findViewById(R.id.btn_e);

        View.OnClickListener toggle = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isEditingToken) exitEditMode();
                if (layoutSciTop.getVisibility() == View.GONE) {
                    //mo rong ra layout sci top va left luon
                    layoutSciTop.setVisibility(View.VISIBLE);
                    layoutSciLeft.setVisibility(View.VISIBLE);
                    btnSwitch.setVisibility(View.GONE);
                    btnE.setVisibility(View.VISIBLE);
                    Button btnRad = findViewById(R.id.btn_rad);
                    if (btnRad != null) {
                        btnRad.setText(isRadian ? "deg" : "rad"); //nhan trang thai nut the hien len chu
                        btnRad.setTextColor(Color.parseColor(isRadian ? "#FF6E40" : "#9E9E9E"));
                    }
                } else {
                    //tat che do khoa hoc an may kia di thoi
                    layoutSciTop.setVisibility(View.GONE);
                    layoutSciLeft.setVisibility(View.GONE);
                    btnSwitch.setVisibility(View.VISIBLE);
                    btnE.setVisibility(View.GONE);
                }
            }
        };

        if (btnSwitch != null) btnSwitch.setOnClickListener(toggle);
        if (btnSwitchSci != null) btnSwitchSci.setOnClickListener(toggle);
    }

    private void setScientificClickListeners() {
        int[] ids = {R.id.btn_sin, R.id.btn_cos, R.id.btn_tan, R.id.btn_ln, R.id.btn_log, R.id.btn_open_bracket, R.id.btn_close_bracket, R.id.btn_power, R.id.btn_sqrt, R.id.btn_pi, R.id.btn_factorial, R.id.btn_inverse, R.id.btn_2nd, R.id.btn_rad, R.id.btn_e};
        View.OnClickListener listener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isEditingToken) exitEditMode();
                Button b = (Button) v; String text = b.getText().toString(); //lay chuoi ten text cua button luon lam input cho mhanh
                if (isCalculated) { input = ""; isCalculated = false; }
                switch (text) {
                    case "sin": case "cos": case "tan": case "ln": case "lg": input += text + "("; break; //ghep them dau ngoac don cho de nhin de tinh hon
                    case "√x": input += "√("; break;
                    case "x²": if (!input.isEmpty()) input += "^2"; break;
                    case "xʸ": if (!input.isEmpty()) input += "^"; break;
                    case "x!": if (!input.isEmpty()) input += "!"; break;
                    case "1/x": input += "1/("; break;
                    case "rad": case "deg":
                        isRadian = !isRadian; //doi nguoc lai cai flat radian
                        b.setText(isRadian ? "deg" : "rad");
                        b.setTextColor(Color.parseColor(isRadian ? "#FF6E40" : "#9E9E9E"));
                        b.setAlpha(1.0f); return;
                    case "2nd": return;
                    default: input += text; break;
                }
                calculateRealTime();
            }
        };
        for (int id : ids) { try { findViewById(id).setOnClickListener(listener); } catch (Exception ignored) {} } //try catch kieu cho co ne
    }

    private void pushToHistory() {
        String old = tvHistory.getText().toString();
        if (!old.isEmpty()) old += "\n\n"; //xuong doc cach nhau ra chut ch de xem
        tvHistory.setText(old + lastExpression + "\n= " + resulf);
        tvHistory.post(new Runnable() {
            @Override
            public void run() {
                //cuong cai text lich su xuong duoi cung do co the bi dai
                if (tvHistory.getLayout() != null) {
                    int scroll = tvHistory.getLayout().getLineTop(tvHistory.getLineCount()) - tvHistory.getHeight();
                    tvHistory.scrollTo(0, Math.max(scroll, 0));
                }
            }
        });
        dbHelper.addHistory(lastExpression, resulf); //luu vo db database chot phat cuoi
    }
}