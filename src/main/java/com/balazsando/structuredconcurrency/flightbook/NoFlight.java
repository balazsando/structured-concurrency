package com.balazsando.structuredconcurrency.flightbook;

public class NoFlight implements Travel {
    @Override
    public int price() {
        return 0;
    }

    @Override
    public String from() {
        return "";
    }

    @Override
    public String to() {
        return "";
    }

    @Override
    public String airline() {
        return "";
    }
}
