package com.balazsando.structuredconcurrency.flightbook;


public record TravelQuery(String from, String to) {
    public Travel readFromGlobalAirLines() {
        return Flight.readFromGlobalAirlines(from, to);
    }

    public Travel readFromPlanetAirLines() {
        return Flight.readFromPlanetAirlines(from, to);
    }

    public Travel readFromAlphaAirLines() {
        return Flight.readFromAlphaAirlines(from, to);
    }
}
