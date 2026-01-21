package v6.petfinder.com.petfinderv6;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

/**
 * Created by Darrell Carl on 09/01/2017.
 */

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "petfinderdb"; //DATABASE
       //Table Name
       //Table Name
    public static final String COL_ID ="ID";
    public static final String COL_PETLOC = "petLocation";
    public static final String COL_PETLATLNG = "petLatlng";
    public static final String COL_PETLOG = "petLog";

    public static final String COL_PETNUM = " petNumber";


    public static final String TABLE_NAME = "pet_tbl";
    public static final String TABLE_NUMBER = "number_tbl";

    public static final String TABLE_LOGS = "petlogs_tbl";
    public static final String COL_LOCATED_SUCCESS = " pet_success";
    public static final String COL_LOCATED_FAIL = " pet_fail";


    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE table " + TABLE_NAME + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, petLog TEXT, petLocation TEXT, petLatlng TEXT)");
        db.execSQL("CREATE table " + TABLE_NUMBER + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, petNumber TEXT)");
        db.execSQL("CREATE table " + TABLE_LOGS + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, pet_success INTEGER, pet_fail INTEGER)");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NUMBER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOGS);

        onCreate(db);
    }

    public SQLiteDatabase openDB(SQLiteDatabase db) {
        db = this.getWritableDatabase();
        return db;
    }
//    public boolean insertData(String petName, String deviceID){
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues contentValues = new ContentValues();
//        contentValues.put(COL_2, petName);
//        contentValues.put(COL_3, deviceID);
//        long result = db.insert(TABLE_NAME, null, contentValues);
//
//        if (result == -1){
//            return false;
//        } else {
//            return true;
//        }
//    }

    public boolean checkDB(){
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NUMBER, null);
         if(cursor != null){
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            if(count > 0){
                return true;
            }
            cursor.close();
        }
        return false;
    }


    public boolean checkDBTableLogs(){
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_LOGS, null);
        if(cursor != null){
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            if(count > 0){
                return true;
            }
            cursor.close();
        }
        return false;
    }

    public boolean updateNumber(String updateNumber){
        String id = "1";
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_PETNUM, updateNumber);
        db.update(TABLE_NUMBER, contentValues, "ID = ?", new String[] { id });
        return true;
    }



    public boolean addLog(String timeLog, String petAddr, String petLatlng)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_PETLOG, timeLog);
        contentValues.put(COL_PETLOC, petAddr);
        contentValues.put(COL_PETLATLNG, petLatlng);

        long result = db.insert(TABLE_NAME, null, contentValues);

        if (result == -1)
        {
            return false;
        }
        else
        {
            return true;
        }
    }

    public Cursor getListContents()
    {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor data = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY ID DESC", null);
        return data;
    }

    public Cursor getPetlog(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor result = db.rawQuery("SELECT " + COL_PETLATLNG + ", " + COL_PETLOG + " from " + TABLE_NAME +
                " WHERE id=" + Integer.toString(id), null); //get the id
        return result;
    }

    public Cursor getPetNumber() {
        int id = 1;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor result = db.rawQuery("SELECT " + COL_PETNUM + " from " + TABLE_NUMBER +
                " WHERE id=" + Integer.toString(id), null); //get the id
        return result;
    }

    public Cursor getLatestAddress() {

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor result = db.rawQuery("SELECT MAX(ID), " + COL_PETLOC + " from " + TABLE_NAME, null); //get the id
        return result;
    }

    public Cursor getTimeLog() {

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor result = db.rawQuery("SELECT MAX(ID), " + COL_PETLOG + " from " + TABLE_NAME, null); //get the id
        return result;
    }


    public boolean insertNumber()
    {
        if (!checkDB()){
            String num = "09059343957";
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_PETNUM, num);

            long result = db.insert(TABLE_NUMBER, null, contentValues);

            if (result == -1)
            {
                return false;
            }
            else
            {
                return true;
            }
        } else
            return false;

    }

    public boolean insertZero()
    {
        if (!checkDBTableLogs()){
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_LOCATED_SUCCESS, 0);
            contentValues.put(COL_LOCATED_FAIL, 0);

            long result = db.insert(TABLE_LOGS, null, contentValues);

            if (result == -1)
            {
                return false;
            }
            else
            {
                return true;
            }
        } else
            return false;

    }

    public Cursor getSuccessFail() {

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor result = db.rawQuery("SELECT " + COL_LOCATED_SUCCESS + ", "+ COL_LOCATED_FAIL + " from " + TABLE_LOGS +
                " WHERE ID LIMIT 1", null); //get the id
        return result;
    }

    public void updateSucess(){
        Log.d("I'm In UPDATE SUCCESS", "I'm In SUCCESS");
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE " + TABLE_LOGS + " SET " + COL_LOCATED_SUCCESS + " = " + COL_LOCATED_SUCCESS + " +1 WHERE ID = 1");
        db.close();
    }

    public void updateFail(){
        Log.d("I'm In UPDATE FAIL", "I'm In UPDATE FAIL");
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE " + TABLE_LOGS + " SET " + COL_LOCATED_FAIL + " = " + COL_LOCATED_FAIL + " +1 WHERE ID = 1");
        db.close();
    }


}
