package com.example.hangoverparking;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;


public class DBHandler extends SQLiteOpenHelper {

    // creating a constant variables for our database.
    // below variable is for our database name.
    private static final String DB_NAME = "hangoverdb";

    // below int is our database version
    private static final int DB_VERSION = 2;

    // below variable is for our table name.
    private static final String TABLE_NAME = "parking";

    // below variable is for our id column.
    private static final String ID = "id";

    // below variable is for our course name column
    private static final String ADDRESS = "address";

    // below variable id for our course duration column.
    private static final String LATITUDE = "latitude";

    // below variable for our course description column.
    private static final String LONGITUDE = "longitude";

    private static final String CITY = "city";

    private static final String STATE = "state";

    private static final String COUNTRY = "country";

    private static final String POSTALCODE = "postalcode";

    private static final String FLG = "flg";
    // below variable is for our course tracks column.
    private static final String DATETIME = "datetime";

    // creating a constructor for our database handler.
    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // below method is for creating a database by running a sqlite query
    @Override
    public void onCreate(SQLiteDatabase db) {
        // on below line we are creating
        // an sqlite query and we are
        // setting our column names
        // along with their data types.
        String query = "CREATE TABLE " + TABLE_NAME + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ADDRESS + " TEXT,"
                + LATITUDE + " DOUBLE,"
                + LONGITUDE + " DOUBLE,"
                + CITY + " TEXT,"
                + STATE + " TEXT,"
                + COUNTRY + " TEXT,"
                + POSTALCODE + " TEXT,"
               // + FLG +"INTEGER,"
                + DATETIME + " DATE)";

        // at last we are calling a exec sql
        // method to execute above sql query
        db.execSQL(query);
    }

    // this method is use to add new course to our sqlite database.
    public void addNewParking(String address, double latitude, double longitude, String city, String state, String country, String postalcode, Date date, int flg) {

        // on below line we are creating a variable for
        // our sqlite database and calling writable method
        // as we are writing data in our database.
        SQLiteDatabase db = this.getWritableDatabase();

        // on below line we are creating a
        // variable for content values.
        ContentValues values = new ContentValues();

        // on below line we are passing all values
        // along with its key and value pair.
        values.put(ADDRESS, address);
        values.put(LATITUDE, latitude);
        values.put(LONGITUDE, longitude);
        values.put(CITY, city);
        values.put(STATE, state);
        values.put(COUNTRY, country);
        values.put(POSTALCODE, postalcode);
       // values.put(FLG,flg);
        DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss");
        String strDate = dateFormat.format(date);
        values.put(DATETIME, strDate);

        // after adding all values we are passing
        // content values to our table.
        db.insert(TABLE_NAME, null, values);

        // at last we are closing our
        // database after adding database.
        db.close();
    }

    public void SendParking(){

    }

    @SuppressLint("Range")
    public ArrayList<Parking> getAllParkings() throws ParseException {



        ArrayList<Parking> array_list = new ArrayList<>();

        //hp = new HashMap();
        try{
            SQLiteDatabase db = this.getReadableDatabase();


        Cursor res =  db.rawQuery( "select address, latitude, longitude, datetime from "+TABLE_NAME+" ORDER BY datetime DESC", null );
        res.moveToFirst();

        while(res.isAfterLast() == false){
            String addr = res.getString(0);
            String lat = res.getString(1);
            String lng = res.getString(2);
            String dt = res.getString(3);
            Date date= parseDate(dt, "dd/MM/yyyy hh:mm:ss");
            array_list.add(new Parking(R.drawable.pimage, addr, lat, lng, date));
            res.moveToNext();
        }
        }catch (Exception ex){
        String sd = ex.getMessage().toString();
        }
        return array_list;
    }

    private Date parseDate(String date, String format) throws ParseException
    {
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        return formatter.parse(date);
    }

    public void deleteAllParkings() {



        ArrayList<Parking> array_list = new ArrayList<>();

        //hp = new HashMap();
        SQLiteDatabase db = this.getReadableDatabase();
        int rowsDeleted = db.delete(TABLE_NAME, null, null);
        Log.d("DELETE", rowsDeleted + " rows deleted from my_table");

    }

    public Cursor getAll() {
        return this.getWritableDatabase().query("parking",null,null,null,null,null,null);
    }
    public long delete(long id) {
        return this.getWritableDatabase().delete(TABLE_NAME,"_id=?",new String[]{String.valueOf(id)});
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // this method is called to check if the table exists already.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}