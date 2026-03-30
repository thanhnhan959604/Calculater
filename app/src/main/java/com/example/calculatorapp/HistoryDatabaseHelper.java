package com.example.calculatorapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class HistoryDatabaseHelper extends SQLiteOpenHelper {

    //khai bao may cai bien hang so cho ten file db r phien ban de xai dai lau
    private static final String DATABASE_NAME = "CalculatorHistory.db";
    private static final int DATABASE_VERSION = 1;

    //ten bang vs ba cai ten cot d de ti nua query cho de k bi nham ten
    private static final String TABLE_HISTORY = "history";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_EXPRESSION = "expression"; // vd: 1+1 (luu bieu thuc ne)
    private static final String COLUMN_RESULT = "result";         // vd: 2 (luu luon cai ket qua do vao day)

    public HistoryDatabaseHelper(Context context) {
        //goi ham tao cua thang cha la xong ch k lam chi nhieu
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        //lan dau cai app vao chua co gi thi tao bang history trong sqlite ne
        //xai cai kieu text luu chuoi het cho de xuli r set id tu dong tang len
        String createTable = "CREATE TABLE " + TABLE_HISTORY + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_EXPRESSION + " TEXT, " +
                COLUMN_RESULT + " TEXT)";
        db.execSQL(createTable); //chay lenh sql thuc thi tao bang luon
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        //neu ma app co up phien ban data base thi xoa pa no bang cu r tao lai cai moi tinh
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        onCreate(db);
    }

    // 1. luu phep tinh moi vao csdl
    public void addHistory(String expression, String result) {
        SQLiteDatabase db = this.getWritableDatabase(); //mo ket noi xin quyen de viet vao db
        ContentValues values = new ContentValues(); //tao cai tui giong cai map r put data vao tung cot mong muon

        values.put(COLUMN_EXPRESSION, expression);
        values.put(COLUMN_RESULT, result);

        db.insert(TABLE_HISTORY, null, values); //insert nhet vao bang history thoi
        db.close(); //nhet xong roi thi dong cua lai cho bo nho no nhe nhang
    }

    // 2. lay toan bo lich su r Noi chuoi san thanh cuc string de in ra man hinh ben kia lun
    public String getAllHistoryAsString() {
        //xai strig builder cho toi uu hieu nang ghep chuoi do bi lag may
        StringBuilder historyBuilder = new StringBuilder();
        SQLiteDatabase db = this.getReadableDatabase(); //chi xin quyen read de doc data thoi cho nhanh
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HISTORY, null); //select lay tat ca row ra

        //con tro chay toi row dau tien thi bat dau vao do while de lay tưng dong
        if (cursor.moveToFirst()) {
            do {
                //lay text trong cot chieu qua bien string
                String expression = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPRESSION));
                String result = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RESULT));

                //neu k phai dong dau tien thi xún dòng 2 phat cho tach roi ra de nhin
                if (historyBuilder.length() > 0) {
                    historyBuilder.append("\n\n");
                }
                //ghep lai thanh chuoi full bieu thuc rong xúng dong bang ket qua
                historyBuilder.append(expression).append("\n= ").append(result);
            } while (cursor.moveToNext()); //lam tiep den khi tro xuong day thig thoi stop
        }
        cursor.close(); //giai phong tro r dong db lai
        db.close();

        return historyBuilder.toString(); //tra ve nguyen cuc text dai ngoang cho acitity hien thi
    }

    // 3. bam vo cai thung rac la vao day de Xoa sach cmn lich su luon
    public void deleteAllHistory() {
        SQLiteDatabase db = this.getWritableDatabase(); //xin quyen ghi de tieu diet
        db.execSQL("DELETE FROM " + TABLE_HISTORY); //chay truc tiep lenh delte rong tuyech lun
        db.close();
    }
}