package com.mycompany.mavenproject1;

import javax.swing.*;

public class Mavenproject1 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WeatherApp weatherApp = new WeatherApp();
            weatherApp.start();
        });
    }
}
