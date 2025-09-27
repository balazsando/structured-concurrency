package com.balazsando.structuredconcurrency.flightbook;

public interface Travel {
    int price();

    String from();

    String to();

    String airline();

    static Travel readTravel(TravelQuery multiLegQyuery1, TravelQuery multiLegQuery2, TravelQuery flightQuery) {
        try (var scope = new TravelScope()) {
            scope.fork(() -> Flight.readFlight(flightQuery));
            scope.fork(() -> MultiLegFlight.readMultiLegFlight(multiLegQyuery1, multiLegQuery2));

            scope.join();

            return scope.bestTravel();
        } catch (InterruptedException e) {
            return new NoFlight();
        }
    }
}
