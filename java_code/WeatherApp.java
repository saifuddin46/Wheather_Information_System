package com.mycompany.mavenproject1;

import javax.swing.*;
import java.io.IOException;
import java.net.URLEncoder;

public class WeatherApp {
    private final WeatherApiHandler weatherApiHandler;
    private final WeatherParser weatherParser;

    public WeatherApp() {
        this.weatherApiHandler = new WeatherApiHandler();
        this.weatherParser = new WeatherParser();
    }

    public void start() {
        WeatherGUI.createAndShowGUI(new WeatherGUI.WeatherHandler() {
            @Override
            public void showWeather(JTextArea resultTextArea) {
                try {
                    String currentWeatherApiUrl = String.format("%s/current.json?key=%s&q=%s", WeatherApiHandler.BASE_URL, WeatherApiHandler.API_KEY, WeatherAppConstants.DEFAULT_LOCATION);
                    String forecastApiUrl = String.format("%s/forecast.json?key=%s&q=%s&days=3", WeatherApiHandler.BASE_URL, WeatherApiHandler.API_KEY, WeatherAppConstants.DEFAULT_LOCATION);

                    String currentWeatherJson = weatherApiHandler.getWeatherData(currentWeatherApiUrl);
                    String forecastJson = weatherApiHandler.getWeatherData(forecastApiUrl);

                    String weatherInfo = "Current Location: " + WeatherAppConstants.DEFAULT_LOCATION + "\n" +
                            "Weather Information:\n" +
                            weatherParser.parseCurrentWeatherInfo(currentWeatherJson) +
                            "\nForecast Information:\n" +
                            weatherParser.parseForecastInfo(forecastJson);

                    resultTextArea.setText(weatherInfo);
                } catch (IOException ex) {
                    handleWeatherError(resultTextArea);
                }
            }

            @Override
            public void checkWeather(String city, JTextArea resultTextArea, JLabel currentLocationLabel) {
                try {
                    WeatherAppConstants.DEFAULT_LOCATION = city;  
                    currentLocationLabel.setText("Current Location: " + WeatherAppConstants.DEFAULT_LOCATION);

                    String encodedCity = URLEncoder.encode(city, "UTF-8");
                    String currentWeatherApiUrl = String.format("%s/current.json?key=%s&q=%s", WeatherApiHandler.BASE_URL, WeatherApiHandler.API_KEY, encodedCity);
                    String forecastApiUrl = String.format("%s/forecast.json?key=%s&q=%s&days=3", WeatherApiHandler.BASE_URL, WeatherApiHandler.API_KEY, encodedCity);

                    String currentWeatherJson = weatherApiHandler.getWeatherData(currentWeatherApiUrl);
                    String forecastJson = weatherApiHandler.getWeatherData(forecastApiUrl);

                    String weatherInfo = "Current Location: " + WeatherAppConstants.DEFAULT_LOCATION + "\n" +
                            "Weather Information:\n" +
                            weatherParser.parseCurrentWeatherInfo(currentWeatherJson) +
                            "\nForecast Information:\n" +
                            weatherParser.parseForecastInfo(forecastJson);

                    resultTextArea.setText(weatherInfo);
                } catch (IOException ex) {
                    handleWeatherError(resultTextArea);
                }
            }

            private void handleWeatherError(JTextArea resultTextArea) {
                resultTextArea.setText("Failed to retrieve weather data. Please try again.");
            }
        });
    }
}
