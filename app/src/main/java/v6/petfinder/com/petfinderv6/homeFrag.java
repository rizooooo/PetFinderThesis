package v6.petfinder.com.petfinderv6;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Fragment;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.v4.app.ActivityCompat;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by Darrell Carl on 28/01/2017.
 */

public class homeFrag extends Fragment{
    View mView;
    private EditText txtNumber;
    TextView txtPetAddress, txtSuccess, txtFail, txtCost, txtDateTime;
    Button btnNotify;
    FloatingActionButton btnViewNumbers;
    final Context c = getActivity();
    DatabaseHelper myDB;
    SQLiteDatabase db;
    String phoneNumber; //Phone number retreived by DB

    String member1;
    String member2;
    String member3;
    String member4;
    String member5;

    String []member;


    //global phone numbers

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState){
        mView =  inflater.inflate(R.layout.home_fragment, container, false);

        myDB = new DatabaseHelper(getActivity());
        txtNumber = (EditText)mView.findViewById(R.id.txtNumber);
        txtPetAddress = (TextView) mView.findViewById(R.id.txtAddressRecent);
        txtSuccess = (TextView)mView.findViewById(R.id.txtSuccess);
        txtFail = (TextView)mView.findViewById(R.id.txtFail);
        txtCost = (TextView)mView.findViewById(R.id.txtCreditsCost);
        txtDateTime = (TextView)mView.findViewById(R.id.txtDateTime);
        btnViewNumbers = (FloatingActionButton)mView.findViewById((R.id.btnViewNumbers));
        btnNotify = (Button)mView.findViewById((R.id.btnNotify));

        getPetNumber();
        getPetAddress();
        getPetDateTime();
        getLogsSucessandFail();

        btnViewNumbers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Context context = getActivity().getApplicationContext();
                LayoutInflater layoutInflaterAndroid = LayoutInflater.from(v.getContext());
                View sView = layoutInflaterAndroid.inflate(R.layout.prompts, null);
                AlertDialog.Builder alertDialogBuilderUserInput = new AlertDialog.Builder(v.getContext());
                alertDialogBuilderUserInput.setView(sView);

                final EditText userInputDialogEditText1 = (EditText) sView.findViewById(R.id.userInputDialog1);
                final EditText userInputDialogEditText2 = (EditText) sView.findViewById(R.id.userInputDialog2);
                final EditText userInputDialogEditText3 = (EditText) sView.findViewById(R.id.userInputDialog3);
                final EditText userInputDialogEditText4 = (EditText) sView.findViewById(R.id.userInputDialog4);
                final EditText userInputDialogEditText5 = (EditText) sView.findViewById(R.id.userInputDialog5);

                member1 = userInputDialogEditText1.getText().toString();
                member2 = userInputDialogEditText2.getText().toString();
                member3 = userInputDialogEditText3.getText().toString();
                member4 = userInputDialogEditText4.getText().toString();
                member5 = userInputDialogEditText5.getText().toString();



                userInputDialogEditText1.setText("+639059343057");
                userInputDialogEditText2.setText("+639273830363");
                userInputDialogEditText3.setText("+639165241625");
                userInputDialogEditText4.setText("+639261625420");
                userInputDialogEditText5.setText("+639067580116");
                alertDialogBuilderUserInput
                        .setCancelable(false)
                        .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialogBox, int id) {

//                                if (userInputDialogEditText1.length() < 11){
//                                    Toast.makeText(context, "Number must be 11 digits", Toast.LENGTH_LONG).show();
//                                    getPetNumber();
//                                    Log.d("11", "11");
//                                } else{
//
//                                    if (myDB.updateNumber(userInputDialogEditText1.getText().toString()) == true){
//                                        Toast.makeText(context, "Successfully saved Pet Finder Number", Toast.LENGTH_LONG).show();
//                                        getPetNumber();
//                                        Log.d("Sucess", "Success");
//                                    }
//                                    else {
//                                        getPetNumber();
//                                        Log.d("Fail", "Fail");
//                                    }

                                    Log.d("25", "25");
//                                }
                            }
                        })

                        .setNegativeButton("Cancel",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialogBox, int id) {
                                        dialogBox.cancel();
                                    }
                                });

                AlertDialog alertDialogAndroid = alertDialogBuilderUserInput.create();
                alertDialogAndroid.setTitle("Device Number");
                alertDialogAndroid.show();
            }
        });


            btnNotify.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//
                        ((MainActivity) getActivity()).sendtoMembers1(member1);
                    ((MainActivity) getActivity()).sendtoMembers2(member2);
                    ((MainActivity) getActivity()).sendtoMembers3(member3);
                    ((MainActivity) getActivity()).sendtoMembers4(member4);
                    ((MainActivity) getActivity()).sendtoMembers5(member5);


                }
            });

        return mView;
    }

    public void getPetNumber(){
        Cursor result = myDB.getPetNumber();
        while(result.moveToNext()) {
            Log.d("ID  ", result.getString(0));
            txtNumber.setText(result.getString(0));
            phoneNumber = result.getString(0);
        }
    }

    public void getPetAddress(){
        Cursor result = myDB.getLatestAddress();
        while(result.moveToNext()) {

            if (result.getString(1) == "" || result.getString(1) == null || result.getString(1).length() == 0){
                txtPetAddress.setText("No Address yet");
            } else {
                Log.d("PET ADDRESS  ", result.getString(1));
                txtPetAddress.setText(result.getString(1));
            }
        }
    }

    public void getPetDateTime(){
        Cursor result = myDB.getTimeLog();
        while(result.moveToNext()) {

            if(result.getString(1) == "" || result.getString(1) == null || result.getString(1).length() == 0){
                txtDateTime.setText("No Date & Time Yet");
            } else {
                Log.d("PET ADDRESS  ", result.getString(1));
                txtDateTime.setText(result.getString(1));
            }
        }
    }

    public void getLogsSucessandFail(){
        Cursor result = myDB.getSuccessFail();
        while(result.moveToNext()) {
            Log.d("Sucess  ", result.getString(0));
            txtSuccess.setText(result.getString(0));
            txtCost.setText(result.getString(0));
            Log.d("Fail  ", result.getString(1));
            txtFail.setText(result.getString(1));
        }
    }

}
