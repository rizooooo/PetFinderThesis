package v6.petfinder.com.petfinderv6;

import android.Manifest;
import android.app.Fragment;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.v4.app.ActivityCompat;
import android.telephony.SmsMessage;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by Darrell Carl on 28/01/2017.
 */

public class trackingFrag extends Fragment implements OnMapReadyCallback {
    //GOOGLE MAP VARIABLES//
    GoogleMap mGoogleMap;
    MapView mMapView;
    View mView;
    String phoneNumber;
    //GOOGLE MAP VARIABLES//

    DatabaseHelper myDB;
    SQLiteDatabase db;

    ProgressDialog dialog, dialogCheck;

    boolean smsReceived = false;

    FloatingActionButton btnTrack;

    String senderNumber;
    String sms = "";
    String smsBody;

    double LatitudeLocation, LongitudeLocation;

    public RequestQueue requestQueue;
    BroadcastReceiver receiver = null;

    IntentFilter filter = new IntentFilter("android.provider.Telephony.SMS_RECEIVED");


    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState){
        mView =  inflater.inflate(R.layout.track_fragment, container, false);
        getPetNumber();
        Log.d("Pet Number", phoneNumber);
        myDB = new DatabaseHelper(getActivity());
        return mView;
    }

    public void onDestroy(){
        super.onDestroy();
        getActivity().unregisterReceiver(receiver);
    }

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        myDB = new DatabaseHelper(getActivity());
        requestQueue = Volley.newRequestQueue(getActivity());
        IntentFilter filter = new IntentFilter("android.provider.Telephony.SMS_RECEIVED");
        receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context arr0, Intent arr1) {
                processReceive(arr0, arr1);

            }
        };
        getActivity().registerReceiver(receiver,filter);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mMapView = (MapView) mView.findViewById(R.id.map);
        if (mMapView != null) {
            mMapView.onCreate(null);
            mMapView.onResume();
            mMapView.getMapAsync(this);

        }
    }

    @Override
    public void onPause() {
        mMapView.onPause();
        super.onPause();
    }


    @Override
    public void onMapReady(final GoogleMap googleMap) {
        MapsInitializer.initialize(getActivity());
        mGoogleMap = googleMap;
        googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        FloatingActionButton btnZoomIn = (FloatingActionButton)mView.findViewById(R.id.btnZoomIn);
        FloatingActionButton btnZoomOut = (FloatingActionButton)mView.findViewById(R.id.btnZoomOut);
        FloatingActionButton btnEarth = (FloatingActionButton)mView.findViewById(R.id.btnEarth);
        btnTrack = (FloatingActionButton)mView.findViewById(R.id.btnTrack);

        btnZoomIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mGoogleMap.animateCamera(CameraUpdateFactory.zoomIn());
            }
        });

        btnZoomOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mGoogleMap.animateCamera(CameraUpdateFactory.zoomOut());
            }
        });

        btnEarth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeType();
            }
        });

        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(),new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        } else{
            if(!googleMap.isMyLocationEnabled())
                googleMap.setMyLocationEnabled(true);
                googleMap.getUiSettings().setCompassEnabled(false);
                googleMap.getUiSettings().setZoomControlsEnabled(false);
                googleMap.getUiSettings().setMapToolbarEnabled(false);
            LocationManager lm = (LocationManager)getActivity().getSystemService(Context.LOCATION_SERVICE);
            Location myLocation = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);

            if (myLocation == null) {
                Criteria criteria = new Criteria();
                criteria.setAccuracy(Criteria.ACCURACY_COARSE);
                String provider = lm.getBestProvider(criteria, true);
                myLocation = lm.getLastKnownLocation(provider);
            }

            if(myLocation!=null){
                LatLng userLocation = new LatLng(myLocation.getLatitude(), myLocation.getLongitude());
                CameraPosition myLoc = CameraPosition.builder().target(userLocation).zoom(-50).bearing(0).tilt(45).build();
                googleMap.moveCamera(CameraUpdateFactory.newCameraPosition(myLoc));
            }
        }
            showPhilippines();

            btnTrack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (checkConnection() == true)
                    {
                        if(smsReceived == true)
                        {
                            JsonObjectRequest request = new JsonObjectRequest("https://maps.googleapis.com/maps/api/geocode/json?latlng=" + LatitudeLocation + "," + LongitudeLocation + "&key=AIzaSyDCo1KtYFsYsILlPPbXoLT5rMHkxU1T3cU", new Response.Listener<JSONObject>() {
                                @Override
                                public void onResponse(JSONObject response) {
                                    try {
                                        String address = response.getJSONArray("results").getJSONObject(0).getString("formatted_address");
                                        String Latlng = LatitudeLocation + "," + LongitudeLocation;
                                        String myDate = new SimpleDateFormat("MMM dd").format(new Date());
                                        String myTime = new SimpleDateFormat("hh:mm a").format(new Date());
                                        int height = 100;
                                        int width = 60;
                                        BitmapDrawable bitmapdraw=(BitmapDrawable)getResources().getDrawable(R.drawable.marker);

                                        Bitmap b=bitmapdraw.getBitmap();
                                        Bitmap smallMarker = Bitmap.createScaledBitmap(b, width, height, false);
                                        if (b!= smallMarker){
                                            b.recycle();
                                        }
                                        LatLng petLocation = new LatLng(LatitudeLocation, LongitudeLocation);
                                        Marker marker = googleMap.addMarker(new MarkerOptions().position(petLocation).title("Your Pet Was Found!").snippet(address).icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));
                                        marker.showInfoWindow();
                                        CameraPosition petLoc = CameraPosition.builder().target(petLocation).zoom(16).bearing(0).tilt(45).build();
                                        googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(petLoc));
                                        insertDB(myDate + " at " + myTime, address, Latlng);
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {

                                }
                            });
                            requestQueue.add(request);
                        }
                        else
                        {
                            //dialog = ProgressDialog.show(getActivity(), "", "Locating Pet. Please wait...", true);
                            ((MainActivity)getActivity()).sendSMS();
                            dialogCheck = ProgressDialog.show(getActivity(), "", "Checking Device. Please wait...", true);
                        }
                    }
                    else{
                        Toast.makeText(getActivity(), "Please check your Internet Connection", Toast.LENGTH_SHORT).show();
                    }
                }
            });
    }

    public void changeType(){
        if (mGoogleMap.getMapType() == GoogleMap.MAP_TYPE_NORMAL){
            mGoogleMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
        }
        else{
            mGoogleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        }
    }

    public void showPhilippines(){
        LatLng philippines = new LatLng(12.8797,  121.7740);
        CameraPosition Liberty = CameraPosition.builder().target(philippines).zoom(16).bearing(0).tilt(45).build();
        mGoogleMap.moveCamera(CameraUpdateFactory.newCameraPosition(Liberty));
        mGoogleMap.moveCamera( CameraUpdateFactory.newLatLngZoom(philippines , 5f) );
    }

    public boolean checkConnection(){
        ConnectivityManager cManager = (ConnectivityManager)getActivity().getSystemService(getActivity().CONNECTIVITY_SERVICE);
        NetworkInfo nInfo = cManager.getActiveNetworkInfo();
        if(nInfo!=null && nInfo.isConnected()) {
            return true;
        } else {
            return false;
        }
    }

    public void processReceive(Context context, Intent intent)
    {
        Bundle bundle = intent.getExtras();
        Object[] objArr = (Object[])bundle.get("pdus");

        for (int i = 0; i < objArr.length; i++) {
            SmsMessage smsMsg = SmsMessage.createFromPdu((byte[]) objArr[i]);
            smsBody = smsMsg.getMessageBody();
            senderNumber = smsMsg.getDisplayOriginatingAddress();
            sms += "From: " + senderNumber + "\nContent" + smsBody + "\n";

        }
        getPetNumber();
        String phoneNumberPet = "+63" + phoneNumber.substring(1);
        Log.d("sender Number", senderNumber);
        Log.d("PHONE Number PET", phoneNumberPet);
        if (senderNumber.contains(phoneNumberPet)) {
            Log.d("TEST", smsBody);
            if(smsBody.contains("ONLINE")){
                dialogCheck.dismiss();
               // ((MainActivity)getActivity()).sendSMSLatLng(); IF USING THE DEVICE
                dialog = ProgressDialog.show(getActivity(), "", "Getting Latitude and Longitude. Please wait...", true);
            }
            if(smsBody.contains(",") && !smsBody.contains("0.00")){
                myDB.updateSucess();
                if (dialog != null){
                    dialog.dismiss();
                }
                if (dialogCheck !=null){
                    dialogCheck.dismiss();
                }
                extractLatLongSMS(smsBody);
                smsReceived = true;
                btnTrack.performClick();
            }

            if(smsBody.contains("0.00,0.00") || smsBody.contains("0.0,0.0") || smsBody.contains("NAN") || smsBody.contains("0.00")){
                Toast.makeText(getActivity(), "Cannot Retrieve Location! Please Try Again!", Toast.LENGTH_LONG).show();
                myDB.updateFail();
                if (dialog != null){
                    dialog.dismiss();
                }
                if (dialogCheck !=null){
                    dialogCheck.dismiss();
                }
            }
        }
    }

    public void extractLatLongSMS(String Latlong) {
        String[] parts = Latlong.split(",");
        LatitudeLocation = Double.parseDouble(parts[0]);
        LongitudeLocation = Double.parseDouble(parts[1]);
    }

    public void insertDB(String timelog, String address, String Latlng){

        db = myDB.openDB(db);
        boolean insertData = myDB.addLog(timelog, address, Latlng);

        if (insertData == true){
            Toast.makeText(getActivity(), "Successfully Saved!", Toast.LENGTH_SHORT);
        }
        else
        {
            Toast.makeText(getActivity(), "Not Successfully Saved", Toast.LENGTH_SHORT);
        }
    }
    public void getPetNumber(){
        Cursor result = myDB.getPetNumber();
        while(result.moveToNext()) {
            Log.d("ID  ", result.getString(0));
            phoneNumber = result.getString(0);
        }
    }
}
