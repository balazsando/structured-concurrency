package com.balazsando.structuredconcurrency.flightbook;

import com.balazsando.structuredconcurrency.weather.Weather;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.StructuredTaskScope;

public class FlightDemo {
    public static final ScopedValue<String> licenseKey = ScopedValue.newInstance();

    static void main(String[] args) {
        String from = "New York";
        String via = "Atlanta";
        String to = "San Francisco";

        TravelQuery flightQuery = new TravelQuery(from, to);
        TravelQuery multiLegQuery1 = new TravelQuery(from, via);
        TravelQuery multiLegQuery2 = new TravelQuery(via, to);

        var start = Instant.now();

        ScopedValue.where(licenseKey, "KEY_1").run(
                () -> {
                    Page page = readPage(multiLegQuery1, multiLegQuery2, flightQuery);
                    System.out.println("Page: " + page);
                }
        );

//        Page page = readPage(multiLegQuery1, multiLegQuery2, flightQuery);
//        System.out.println("Page: " + page);

        var end = Instant.now();

        System.out.println("Done in " + Duration.between(start, end).toMillis());
    }

    private static Page readPage(TravelQuery multiLegQuery1, TravelQuery multiLegQuery2, TravelQuery flightQuery) {
        try (var scope = new StructuredTaskScope<>()) {
            var task1 = scope.fork(() -> Weather.readWeather());
            var task2 = scope.fork(() -> Travel.readTravel(multiLegQuery1, multiLegQuery2, flightQuery));

            scope.join();

            var weather = task1.get();
            var travel = task2.get();

            return new Page(travel, weather);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
