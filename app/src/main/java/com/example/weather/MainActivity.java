package com.example.weather;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.squareup.picasso.Picasso;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    EditText etCity;
    Button btnSearch;
    TextView tvCity, tvTemp, tvCondition;
    ImageView imgWeather;

    // 🔑 PUT YOUR REAL API KEY HERE
    String API_KEY = "e09bb19330f04a870522cdf431886f22";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCity = findViewById(R.id.etCity);
        btnSearch = findViewById(R.id.btnSearch);
        tvCity = findViewById(R.id.tvCity);
        tvTemp = findViewById(R.id.tvTemp);
        tvCondition = findViewById(R.id.tvCondition);
        imgWeather = findViewById(R.id.imgWeather);

        btnSearch.setOnClickListener(v -> getWeather());
    }

    private void getWeather() {
        String city = etCity.getText().toString().trim();

        if (city.isEmpty()) {
            Toast.makeText(this, "Enter a city name", Toast.LENGTH_SHORT).show();
            return;
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.openweathermap.org/data/2.5/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        WeatherApi api = retrofit.create(WeatherApi.class);

        Call<WeatherResponse> call =
                api.getWeather(city, API_KEY, "metric");

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call,
                                   Response<WeatherResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    WeatherResponse data = response.body();

                    tvCity.setText(data.name);
                    tvTemp.setText(data.main.temp + " °C");
                    tvCondition.setText(data.weather.get(0).description);

                    String iconUrl =
                            "https://openweathermap.org/img/wn/"
                                    + data.weather.get(0).icon + "@2x.png";

                    Picasso.get().load(iconUrl).into(imgWeather);

                } else {
                    Toast.makeText(MainActivity.this,
                            "City not found",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        "Failed: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
