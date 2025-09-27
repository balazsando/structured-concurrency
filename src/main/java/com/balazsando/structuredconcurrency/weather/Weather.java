package com.balazsando.structuredconcurrency.weather;

import com.balazsando.structuredconcurrency.flightbook.FlightDemo;

import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;

import static com.balazsando.virtualthread.BlockingTask.sleepFor;

public record Weather(String weather, String server) {
    public Weather {
        if (!FlightDemo.licenseKey.isBound() || !FlightDemo.licenseKey.get().equals("KEY_1")) {
            throw new IllegalStateException("Invalid licenseKey");
        }
    }

    private static Random random = new Random();

    private enum WeatherForecast {
        SUNNY, RAINY, CLOUDY, WINDY, STORMY, SNOWY
    }

    public static Weather readWeather() {
//        try (var scope = new StructuredTaskScope<Weather>()){
        try (var scope = new StructuredTaskScope.ShutdownOnSuccess<Weather>()){
            var f1 = scope.fork(Weather::readFronInternationalWF);
            var f2 = scope.fork(Weather::readFromGlobalWf);
            var f3 = scope.fork(Weather::readFronInternationalWF);

            scope.join();
//            System.out.println("f1: " + f1.state());
//            if(f1.state() == StructuredTaskScope.Subtask.State.SUCCESS){
//                System.out.println(" " + f1.get());
//            }
//            System.out.println("f2: " + f2.state());
//            if(f2.state() == StructuredTaskScope.Subtask.State.SUCCESS){
//                System.out.println(" " + f2.get());
//            }
//            System.out.println("f3: " + f3.state());
//            if(f3.state() == StructuredTaskScope.Subtask.State.SUCCESS){
//                System.out.println(" " + f3.get());
//            }

            return scope.result();

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public static Weather readFronInternationalWF() {
        sleepFor(random.nextInt(70, 120), ChronoUnit.MILLIS);
        WeatherForecast.values()[random.nextInt(0, 2)].name();
        return new Weather(
                WeatherForecast.values()[random.nextInt(WeatherForecast.values().length)].name(),
                "International Weather Forecast"
        );
    }

    public static Weather readFromGlobalWf() {
//        throw  null;
        sleepFor(random.nextInt(80, 100), ChronoUnit.MILLIS);
        return new Weather(
                WeatherForecast.values()[random.nextInt(WeatherForecast.values().length)].name(),
                "Global Weather Forecast"
        );
    }

    public static Weather readFromPlanetEarthWeatherForceast() {
        sleepFor(random.nextInt(80, 110), ChronoUnit.MILLIS);
        return new Weather(
                WeatherForecast.values()[random.nextInt(WeatherForecast.values().length)].name(),
                "Planet Earth Weather Forecast"
        );
    }
}
