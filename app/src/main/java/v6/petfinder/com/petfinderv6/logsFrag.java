package v6.petfinder.com.petfinderv6;

import android.Manifest;
import android.app.Fragment;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.v4.app.ActivityCompat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.Projection;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;

import static v6.petfinder.com.petfinderv6.R.id.map;

/**
 * Created by Darrell Carl on 28/01/2017.
 */

public class logsFrag extends Fragment implements OnMapReadyCallback {

    View mView;
    DatabaseHelper myDB;
    ArrayList<Pet> userList;
    Pet user;
    ListView listView;
    GoogleMap mGoogleMap;
    MapView mMapView;
    double LatitudeLocation, LongitudeLocation;
    String petLog;
    FloatingActionButton test;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState){
        mView =  inflater.inflate(R.layout.logs_fragment, container, false);
        myDB = new DatabaseHelper(getActivity());
        loadListview();
        return mView;
    }

    public void loadListview(){
        Context context = getActivity().getApplicationContext();
        Toast.makeText(context, "TEST", Toast.LENGTH_LONG).show();

        myDB = new DatabaseHelper(getActivity());
        userList = new ArrayList<>();
        Cursor data = myDB.getListContents();
        int numRows = data.getCount();

        if (numRows == 0 ){
            Toast.makeText(context, "No Pet Logs", Toast.LENGTH_LONG).show();
        }
        else{

            while(data.moveToNext()){
                user = new Pet(data.getInt(0), data.getString(1), data.getString(2));
                userList.add(user);
            }
            ThreeColumn_ListAdapter adapter = new ThreeColumn_ListAdapter(getActivity(), R.layout.list_adapter_view, userList);
            listView = (ListView)mView.findViewById(R.id.lv);
            listView.setAdapter(adapter);
        }
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mMapView = (MapView) mView.findViewById(map);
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

    public void extractLatLongSMS(String Latlong) {
        String[] parts = Latlong.split(",");
        LatitudeLocation = Double.parseDouble(parts[0]);
        LongitudeLocation = Double.parseDouble(parts[1]);
    }


    @Override
    public void onMapReady(final GoogleMap googleMap) {
        MapsInitializer.initialize(getActivity());
        mGoogleMap = googleMap;
        googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(),new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        } else{
            if(!googleMap.isMyLocationEnabled())
                googleMap.setMyLocationEnabled(false);
            googleMap.getUiSettings().setCompassEnabled(false);
            googleMap.getUiSettings().setZoomControlsEnabled(true);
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

            LatLng philippines = new LatLng(12.8797,  121.7740);
            CameraPosition Liberty = CameraPosition.builder().target(philippines).zoom(16).bearing(0).tilt(45).build();
            googleMap.moveCamera(CameraUpdateFactory.newCameraPosition(Liberty));
            googleMap.moveCamera( CameraUpdateFactory.newLatLngZoom(philippines , 5f) );

            final ListView listView = (ListView)mView.findViewById(R.id.lv);
            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    TextView petlog = (TextView)view.findViewById(R.id.txtID);
                    Cursor result = myDB.getPetlog(Integer.parseInt(petlog.getText().toString()));
                    Context context = getActivity().getApplicationContext();

                    while(result.moveToNext()) {
                        Log.d("ID  ", result.getString(0));
                        String latlng = result.getString(0);
                        petLog = result.getString(1);
                        extractLatLongSMS(latlng);
                    }
                    int height = 70;
                    int width = 30;
                    BitmapDrawable bitmapdraw=(BitmapDrawable)getResources().getDrawable(R.drawable.marker);
                    Bitmap b=bitmapdraw.getBitmap();
                    Bitmap smallMarker = Bitmap.createScaledBitmap(b, width, height, false);

                    LatLng petLocation = new LatLng(LatitudeLocation, LongitudeLocation);
                    Marker marker = googleMap.addMarker(new MarkerOptions().position(petLocation).title("Pet Found at").snippet(petLog).icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));
                    marker.showInfoWindow();
                    CameraPosition petLoc = CameraPosition.builder().target(petLocation).zoom(12).bearing(30).tilt(45).build();


                    googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(petLoc));

                }

            });



        }


    }
}
