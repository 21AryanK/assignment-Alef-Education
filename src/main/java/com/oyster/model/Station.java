package com.oyster.model;

import java.util.Set;

public enum Station {

    HOLBORN(Set.of(1)),
    ALDGATE(Set.of(1)),
    EARLS_COURT(Set.of(1, 2)),
    HAMMERSMITH(Set.of(2)),
    ARSENAL(Set.of(2)),
    WIMBLEDON(Set.of(3));

    private final Set<Integer> zones;

    Station(Set<Integer> zones) {
        this.zones = zones;
    }

    public Set<Integer> getZones() {
        return zones;
    }
}
