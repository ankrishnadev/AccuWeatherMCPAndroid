package com.example.accuWeatherMcp.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.accuWeatherMcp.data.remote.WeatherMcpService
import com.example.accuWeatherMcp.data.repository.WeatherRepositoryImpl
import com.example.accuWeatherMcp.domain.usecase.GetWeatherUseCase
import com.example.accuWeatherMcp.presentation.weather.WeatherScreen
import com.example.accuWeatherMcp.presentation.weather.WeatherViewModel
import com.example.accuWeatherMcp.ui.theme.AccuWeatherMCPTheme
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Manual DI for now (You can replace this with Hilt/Koin later)
        val api = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(OkHttpClient.Builder().addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }).build())
            .build()
            .create(WeatherMcpService::class.java)

        val repository = WeatherRepositoryImpl(api)
        val getWeatherUseCase = GetWeatherUseCase(repository)
        val viewModel = WeatherViewModel(getWeatherUseCase)

        enableEdgeToEdge()
        setContent {
            AccuWeatherMCPTheme {
                WeatherScreen(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
