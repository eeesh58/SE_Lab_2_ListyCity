package com.example.listycity;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import java.util.ArrayList;
import android.widget.Button;
import android.app.AlertDialog;
import android.widget.EditText;



public class MainActivity extends AppCompatActivity {

    ListView cityList;
    ArrayAdapter<String> cityAdapter;
    ArrayList<String> dataList;

    Button addCityBtn;
    Button deleteCityBtn;
    int selectedIndex = -1;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        cityList = findViewById(R.id.city_list);

        String[] cities = {
                "Edmonton",
                "Vancouver",
                "Moscow",
                "Sydney",
                "Berlin",
                "Vienna",
                "Tokyo",
                "Beijing",
                "Osaka",
                "New Delhi"
        };

        dataList = new ArrayList<>();

        for (int i = 0; i < cities.length; i++) {
            dataList.add(cities[i]);
        }

        cityAdapter = new ArrayAdapter<>(
                this,
                R.layout.content,
                dataList
        );

        cityList.setAdapter(cityAdapter);
        addCityBtn = findViewById(R.id.add_city_btn);
        deleteCityBtn = findViewById(R.id.delete_city_btn);
        cityList.setOnItemClickListener((parent, view, position, id) -> {
            selectedIndex = position;
        });

        addCityBtn.setOnClickListener(v -> {
            EditText input = new EditText(this);
            input.setHint("Enter city name");

            new AlertDialog.Builder(this)
                    .setTitle("Add City")
                    .setView(input)
                    .setPositiveButton("CONFIRM", (dialog, which) -> {
                        String city = input.getText().toString().trim();
                        if (!city.isEmpty()) {
                            dataList.add(city);
                            cityAdapter.notifyDataSetChanged();
                        }
                    })
                    .setNegativeButton("CANCEL", null)
                    .show();
        });

        deleteCityBtn.setOnClickListener(v -> {
            if (selectedIndex != -1) {
                dataList.remove(selectedIndex);
                selectedIndex = -1;
                cityAdapter.notifyDataSetChanged();
            }
        });



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}