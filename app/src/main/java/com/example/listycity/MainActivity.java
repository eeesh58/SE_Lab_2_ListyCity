package com.example.listycity;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.util.Log;
import android.widget.ListView;
import java.util.ArrayList;
import android.widget.Button;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.QuerySnapshot;



public class MainActivity extends AppCompatActivity implements AddCityFragment.AddCityDialogListener {

    ListView cityList;
    CityArrayAdapter cityAdapter;
    ArrayList<City> dataList;

    private FirebaseFirestore db;
    private CollectionReference citiesRef;

    Button addCityBtn;
    Button deleteCityBtn;
    int selectedIndex = -1;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        cityList = findViewById(R.id.city_list);

//        String[] cities = { "Edmonton", "Vancouver", "Toronto" };
//        String[] provinces = { "AB", "BC", "ON" };
//
//
        dataList = new ArrayList<>();
//        for (int i = 0; i < cities.length; i++) {
//            dataList.add(new City(cities[i], provinces[i]));
//        }

        cityAdapter = new CityArrayAdapter(this, dataList);

        cityList.setAdapter(cityAdapter);
        addCityBtn = findViewById(R.id.add_city_btn);
        deleteCityBtn = findViewById(R.id.delete_city_btn);
        FloatingActionButton fab = findViewById(R.id.button_add_city);

        cityList.setOnItemClickListener((parent, view, position, id) -> {
            selectedIndex = position;
            City cityToEdit = dataList.get(position);
            AddCityFragment.newInstance(cityToEdit, position).show(getSupportFragmentManager(), "EDIT_CITY");
        });

        addCityBtn.setOnClickListener(v -> {
            new AddCityFragment().show(getSupportFragmentManager(), "ADD_CITY");
        });

        fab.setOnClickListener(v -> {
            new AddCityFragment().show(getSupportFragmentManager(), "ADD_CITY");
        });

        deleteCityBtn.setOnClickListener(v -> {
            if (selectedIndex != -1) {

                City cityToDelete = dataList.get(selectedIndex);

                citiesRef.document(cityToDelete.getName())
                        .delete()
                        .addOnSuccessListener(unused ->
                                Log.d("Firestore", "City deleted"))
                        .addOnFailureListener(e ->
                                Log.e("Firestore", e.toString()));

                selectedIndex = -1;
            }
        });



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        db = FirebaseFirestore.getInstance();
        citiesRef = db.collection("cities");

        citiesRef.addSnapshotListener((QuerySnapshot value, FirebaseFirestoreException error) -> {

            if (error != null) {
                Log.e("Firestore", error.toString());
                return;
            }

            if (value != null) {
                dataList.clear();

                for (QueryDocumentSnapshot snapshot : value) {
                    String name = snapshot.getString("name");
                    String province = snapshot.getString("province");

                    dataList.add(new City(name, province));
                }

                cityAdapter.notifyDataSetChanged();
            }
        });
    }

//    @Override
//    public void addCity(City city) {
//        dataList.add(city);
//        cityAdapter.notifyDataSetChanged();
//
//        DocumentReference docRef = citiesRef.document(city.getName());
//        docRef.set(city);
//    }

    @Override
    public void addCity(City city) {

        citiesRef.document(city.getName())
                .set(city)
                .addOnSuccessListener(unused ->
                        Log.d("Firestore", "City added successfully"))
                .addOnFailureListener(e ->
                        Log.e("Firestore", e.toString()));
    }

    @Override
    public void editCity(City city, int position) {
        dataList.set(position, city);
        cityAdapter.notifyDataSetChanged();
    }
}