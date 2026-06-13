package com.oyster.model;

public class Journey {

    private final Station source;
    private final JourneyType type;

    public Journey(Station source, JourneyType type) {
        this.source = source;
        this.type = type;
    }

    public Station getSource() {
        return source;
    }

    public JourneyType getType() {
        return type;
    }
}
