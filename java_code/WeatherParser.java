package com.mycompany.mavenproject1;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WeatherParser {
    private static final Logger LOGGER = Logger.getLogger(WeatherParser.class.getName());

    public static class WeatherInfo {
        private String date;
        private String dayInfo;
        private String astroInfo;
        private String hourlyInfo;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        @Override
        public String toString() {
            return "Date: " + date + "\nDay Information:\n" + dayInfo + "\nAstronomy Information:\n" + astroInfo + "\nHourly Information:\n" + hourlyInfo;
        }
    }

    public String parseCurrentWeatherInfo(String jsonResponse) {
        StringBuilder result = new StringBuilder();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject weatherData = jsonParser.parse(jsonResponse).getAsJsonObject();

            JsonObject current = weatherData.getAsJsonObject("current");
            String conditionText = current.getAsJsonObject("condition").get("text").getAsString();
            double temperatureC = current.get("temp_c").getAsDouble();
            double temperatureF = current.get("temp_f").getAsDouble();
            double windSpeedKph = current.get("wind_kph").getAsDouble();
            double windSpeedMph = current.get("wind_mph").getAsDouble();

            result.append("Current Weather: ").append(conditionText).append("\n");
            result.append("Temperature: ").append(temperatureC).append("°C / ").append(temperatureF).append("°F\n");
            result.append("Wind Speed: ").append(windSpeedKph).append(" kph / ").append(windSpeedMph).append(" mph\n");

            result.append("\n");

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error occurred during parsing current weather data", e);
            result.append("Error occurred during parsing current weather data. Exception: ").append(e.getMessage()).append("\n");
        }

        return result.toString();
    }
   
    public String parseForecastInfo(String jsonResponse) {
        StringBuilder result = new StringBuilder();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject forecastData = jsonParser.parse(jsonResponse).getAsJsonObject();

            if (forecastData.has("forecast") && forecastData.getAsJsonObject("forecast").has("forecastday")) {
                JsonArray forecastDays = forecastData.getAsJsonObject("forecast").getAsJsonArray("forecastday");

                if (forecastDays.size() > 0) {
                    List<WeatherInfo> forecastInfoList = new ArrayList<>();

                    for (JsonElement element : forecastDays) {
                        JsonObject forecastDay = element.getAsJsonObject();

                        WeatherInfo weatherInfo = new WeatherInfo();
                        weatherInfo.setDate(forecastDay.get("date").getAsString());

                        JsonObject day = forecastDay.getAsJsonObject("day");
                        if (day != null) {
                            weatherInfo.dayInfo = parseDayInfo(day);
                        }

                        JsonObject astro = forecastDay.getAsJsonObject("astro");
                        if (astro != null) {
                            weatherInfo.astroInfo = parseAstroInfo(astro);
                        }

                        JsonArray hourlyArray = forecastDay.getAsJsonArray("hour");
                        if (hourlyArray != null) {
                            weatherInfo.hourlyInfo = parseHourlyInfo(hourlyArray);
                        }

                        forecastInfoList.add(weatherInfo);
                    }

                    for (WeatherInfo weatherInfo : forecastInfoList) {
                        result.append(weatherInfo.toString()).append("\n----------------------------\n");
                    }
                } else {
                    result.append("No forecast information available.\n");
                }
            } else {
                result.append("No forecastday information available in the response.\n");
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error occurred during parsing forecast data", e);
            result.append("Error occurred during parsing forecast data. Exception: ").append(e.getMessage()).append("\n");
        }

        return result.toString();
    }
    
    private String parseDayInfo(JsonObject day) {
        StringBuilder result = new StringBuilder();

        JsonElement maxTempCElement = day.get("maxtemp_c");
        JsonElement minTempCElement = day.get("mintemp_c");

        if (maxTempCElement != null && minTempCElement != null) {
            double maxTempC = maxTempCElement.getAsDouble();
            double minTempC = minTempCElement.getAsDouble();

            result.append("Max Temperature: ").append(maxTempC).append("°C\n");
            result.append("Min Temperature: ").append(minTempC).append("°C\n");
        } else {
            result.append("Max/Min Temperature information not available.\n");
        }

        return result.toString();
    }
    
    private String parseAstroInfo(JsonObject astro) {
        StringBuilder result = new StringBuilder();

        result.append("Sunrise: ").append(astro.get("sunrise").getAsString()).append("\n");
        result.append("Sunset: ").append(astro.get("sunset").getAsString()).append("\n");

        return result.toString();
    }
    
    private String parseHourlyInfo(JsonArray hourlyArray) {
        StringBuilder result = new StringBuilder();

        for (JsonElement element : hourlyArray) {
            JsonObject hour = element.getAsJsonObject();
            String time = hour.get("time").getAsString();
            double temperatureC = hour.get("temp_c").getAsDouble();
            String conditionText = hour.getAsJsonObject("condition").get("text").getAsString();
            double windSpeedKph = hour.get("wind_kph").getAsDouble();

            String formattedLine = String.format("Time: %-25sTemperature: %-30sCondition: %-40sWind Speed: %-35s",
                    time, temperatureC + "°C", conditionText, windSpeedKph + " kph");

            result.append(formattedLine).append("\n");
        }

        return result.toString();
    }
}
