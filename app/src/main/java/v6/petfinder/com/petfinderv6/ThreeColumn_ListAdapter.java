package v6.petfinder.com.petfinderv6;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Created by Darrell Carl on 22/01/2017.
 */

public class ThreeColumn_ListAdapter extends ArrayAdapter<Pet> {

    private LayoutInflater mInflater;
    private ArrayList<Pet> pets;
    private int mViewResourceID;

    public ThreeColumn_ListAdapter(Context context, int textViewResourceId, ArrayList<Pet> pets){
        super(context, textViewResourceId, pets);
        this.pets = pets;
        mInflater = (LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mViewResourceID = textViewResourceId;
    }



    public View getView(int position, View convertView, ViewGroup parents){

        convertView = mInflater.inflate(mViewResourceID, null);
        Pet pet = pets.get(position);

        if (pet != null){
            TextView txtid = (TextView)convertView.findViewById(R.id.txtID);
            TextView txtpetlog = (TextView)convertView.findViewById(R.id.txtLog);
            TextView txtaddress = (TextView)convertView.findViewById(R.id.txtAddress);

            txtid.setText((Integer.toString(pet.getId())));
            txtaddress.setText((pet.getAddress()));
            if (txtpetlog != null){
                txtpetlog.setText((pet.getPetLog()));
            }
            if (txtaddress != null){
                txtaddress.setText((pet.getAddress()));
            }
        }

        return convertView;
    }
}
