package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WeatherGUI {
    private static final Logger LOGGER = Logger.getLogger(WeatherGUI.class.getName());
    private static final String API_KEY = "52ca0b29cf85492499e42049231511";
    private static final String BASE_URL = "http://api.weatherapi.com/v1";

    private static String currentLocation = "Bangalore";

    public static void createAndShowGUI(WeatherHandler weatherHandler) {
        JFrame frame = new JFrame("Weather Information System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(173, 216, 230)); 

        JLabel titleLabel = new JLabel("Weather Information System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 102, 204)); 
        frame.add(titleLabel, BorderLayout.NORTH);

        JPanel currentLocationPanel = new JPanel(new BorderLayout());
        currentLocationPanel.setBackground(new Color(240, 248, 255)); 

        JLabel currentLocationLabel = new JLabel("Current Location: " + currentLocation, SwingConstants.CENTER);
        currentLocationLabel.setFont(new Font("Arial", Font.BOLD, 18));
        currentLocationPanel.add(currentLocationLabel, BorderLayout.NORTH);

        JTextArea resultTextArea = new JTextArea();
        resultTextArea.setEditable(false);
        resultTextArea.setFont(new Font("Arial", Font.PLAIN, 16));
        resultTextArea.setLineWrap(true);
        resultTextArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(resultTextArea);
        currentLocationPanel.add(scrollPane, BorderLayout.CENTER);

        frame.add(currentLocationPanel, BorderLayout.CENTER);

        JPanel checkOtherLocationPanel = new JPanel();
        checkOtherLocationPanel.setLayout(new BoxLayout(checkOtherLocationPanel, BoxLayout.Y_AXIS));
        checkOtherLocationPanel.setBackground(new Color(240, 248, 255)); 

        JLabel checkLocationLabel = new JLabel("Check Other Locations");
        checkLocationLabel.setFont(new Font("Arial", Font.BOLD, 16));
        checkOtherLocationPanel.add(checkLocationLabel);

        JTextField cityTextField = new JTextField(15);
        cityTextField.setFont(new Font("Arial", Font.PLAIN, 16));
        checkOtherLocationPanel.add(cityTextField);

        JButton checkWeatherButton = new JButton("Check Weather");
        checkWeatherButton.setFont(new Font("Arial", Font.BOLD, 16));
        checkWeatherButton.setBackground(new Color(0, 102, 204));
        checkWeatherButton.setForeground(Color.WHITE);
        checkWeatherButton.addActionListener(e -> weatherHandler.checkWeather(cityTextField.getText(), resultTextArea, currentLocationLabel));
        checkOtherLocationPanel.add(checkWeatherButton);

        frame.add(checkOtherLocationPanel, BorderLayout.SOUTH);

        weatherHandler.showWeather(resultTextArea);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void showWeatherForCurrentLocation(
        JTextArea resultTextArea, WeatherApiHandler weatherApiHandler, WeatherParser weatherParser) {
    try {
        String currentWeatherApiUrl = String.format("%s/current.json?key=%s&q=%s", BASE_URL, API_KEY, currentLocation);
        String forecastApiUrl = String.format("%s/forecast.json?key=%s&q=%s&days=3", BASE_URL, API_KEY, currentLocation);

        String currentWeatherJson = weatherApiHandler.getWeatherData(currentWeatherApiUrl);
        String forecastJson = weatherApiHandler.getWeatherData(forecastApiUrl);

        String currentWeatherInfo = "Current Location: " + currentLocation + "\n" +
                "Weather Information:\n" +
                weatherParser.parseCurrentWeatherInfo(currentWeatherJson);

        String forecastInfo = "\nForecast Information:\n" +
                weatherParser.parseForecastInfo(forecastJson);

        resultTextArea.setText(currentWeatherInfo + forecastInfo);
    } catch (IOException ex) {
        handleWeatherError(resultTextArea);
    }
    }

    public static void checkWeatherForCity(
            String city, JTextArea resultTextArea, JLabel currentLocationLabel,
            WeatherApiHandler weatherApiHandler, WeatherParser weatherParser) {
        try {
            currentLocation = city;  
            currentLocationLabel.setText("Current Location: " + currentLocation);

            String encodedCity = URLEncoder.encode(city, "UTF-8");
            String currentWeatherApiUrl = String.format("%s/current.json?key=%s&q=%s", BASE_URL, API_KEY, encodedCity);
            String forecastApiUrl = String.format("%s/forecast.json?key=%s&q=%s&days=3", BASE_URL, API_KEY, encodedCity);

            String currentWeatherJson = weatherApiHandler.getWeatherData(currentWeatherApiUrl);
            String forecastJson = weatherApiHandler.getWeatherData(forecastApiUrl);

            String weatherInfo = "Current Location: " + currentLocation + "\n" +
                    "Weather Information:\n" +
                    weatherParser.parseCurrentWeatherInfo(currentWeatherJson) +
                    "\nForecast Information:\n" +
                    weatherParser.parseForecastInfo(forecastJson);

            resultTextArea.setText(weatherInfo);
        } catch (IOException ex) {
            handleWeatherError(resultTextArea);
        }
    }

    private static void handleWeatherError(JTextArea resultTextArea) {
        resultTextArea.setText("Failed to retrieve weather data. Please try again.");
    }

    public interface WeatherHandler {
        void showWeather(JTextArea resultTextArea);

        void checkWeather(String city, JTextArea resultTextArea, JLabel currentLocationLabel);
    }
}
