package com.mycompany.mavenproject1;

import java.io.IOException;

public interface ApiHandler {
    String getWeatherData(String apiUrl) throws IOException;
}
