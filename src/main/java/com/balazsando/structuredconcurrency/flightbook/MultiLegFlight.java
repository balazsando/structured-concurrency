package com.balazsando.structuredconcurrency.flightbook;

import java.util.concurrent.StructuredTaskScope;

public record MultiLegFlight(String from, String via, String to, int price, String airline) implements Travel{

    public static MultiLegFlight of(Travel flight1, Travel flight2) {
        return new MultiLegFlight(flight1.from(), flight1.to(), flight2.to(),
                flight1.price() + flight2.price(), flight1.airline());
    }

    public static Travel readMultiLegFlight(TravelQuery query1, TravelQuery query2) {
        try (var scope = new TravelScope()) {
            scope.fork(() -> readFromGlobalAirlines(query1, query2));
            scope.fork(() -> readFromAlphaAirlines(query1, query2));
            scope.fork(() -> readFromPlanetAirlines(query1, query2));

            scope.join();

            return scope.bestTravel();
        } catch (InterruptedException e) {
            return new NoFlight();
        }
    }

    private static Travel readFromAlphaAirlines(TravelQuery query1, TravelQuery query2) {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var t1 = scope.fork(query1::readFromAlphaAirLines);
            var t2 = scope.fork(query2::readFromAlphaAirLines);

            scope.join();

            return MultiLegFlight.of(t1.get(), t2.get());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private static Travel readFromGlobalAirlines(TravelQuery query1, TravelQuery query2) {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var t1 = scope.fork(query1::readFromGlobalAirLines);
            var t2 = scope.fork(query2::readFromGlobalAirLines);

            scope.join();

            return MultiLegFlight.of(t1.get(), t2.get());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private static Travel readFromPlanetAirlines(TravelQuery query1, TravelQuery query2) {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var t1 = scope.fork(query1::readFromPlanetAirLines);
            var t2 = scope.fork(query2::readFromPlanetAirLines);

            scope.join();

            return MultiLegFlight.of(t1.get(), t2.get());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
