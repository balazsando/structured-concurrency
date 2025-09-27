package com.balazsando.structuredconcurrency.flightbook;

import java.time.temporal.ChronoUnit;
import java.util.Random;

import static com.balazsando.virtualthread.BlockingTask.sleepFor;

public record Flight(String from, String to, int price, String airline) implements Travel{
    private static Random random = new Random();

    public static Travel readFlight(TravelQuery query) {

        try (var scope = new TravelScope()) {
            scope.fork(query::readFromGlobalAirLines);
            scope.fork(query::readFromPlanetAirLines);
            scope.fork(query::readFromAlphaAirLines);

            scope.join();

            return scope.bestTravel();
        } catch (InterruptedException e) {
            return new NoFlight();
        }
    }

    static Travel readFromAlphaAirlines(String from, String to) {
        sleepFor(random.nextInt(80, 100), ChronoUnit.MILLIS);

        if(from.equals("Atlanta") || to.equals("Atlanta")) {
            return new Flight(from, to, random.nextInt(30,50), "Alpha Air Lines");
        }

        return new Flight(from, to,
            random.nextInt(70, 120),
                "Alpha Air Lines");
    }

    static Travel readFromGlobalAirlines(String from, String to) {
        sleepFor(random.nextInt(90, 110), ChronoUnit.MILLIS);

        return new Flight(from, to,
                random.nextInt(60, 90),
                "Global Air Lines");
    }

    static Travel readFromPlanetAirlines(String from, String to) {
        sleepFor(random.nextInt(70, 120), ChronoUnit.MILLIS);

        return new Flight(from, to,
                random.nextInt(70, 90),
                "Planet Air Lines");
    }
}
