package com.balazsando.structuredconcurrency.weather;

public class A_Weather {
    public static void main(String[] args) {
        var wather = Weather.readWeather();
        System.out.println("weather = " + wather);
    }
}
