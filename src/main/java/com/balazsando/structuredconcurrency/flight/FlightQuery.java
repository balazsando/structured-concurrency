package com.balazsando.structuredconcurrency.flight;

public record FlightQuery(String from, String to) {
    public Flight readFromGlobalAirLines() {
        return Flight.readFromGlobalAirlines(from, to);
    }

    public Flight readFromPlanetAirLines() {
        return Flight.readFromPlanetAirlines(from, to);
    }

    public Flight readFromAlphaAirLines() {
        return Flight.readFromAlphaAirlines(from, to);
    }
}
