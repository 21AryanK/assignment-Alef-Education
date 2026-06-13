package com.oyster.service;

import com.oyster.model.Station;

/**
 * Calculates tube fares based on zone crossings.
 *
 * Fare table:
 *   Zone 1 only              → £2.50
 *   One zone outside zone 1  → £2.00
 *   Two zones incl. zone 1   → £3.00
 *   Two zones excl. zone 1   → £2.25
 *   Three or more zones      → £3.20
 *
 * When a station spans multiple zones (e.g. Earl's Court: zones 1 & 2),
 * all zone-pair combinations are tried and the cheapest wins.
 */
public class FareCalculatorService {

    public static final double MAX_FARE = 3.20;
    public static final double BUS_FARE = 1.80;

    public double calculateFare(Station source, Station destination) {
        double minFare = Double.MAX_VALUE;

        for (int sourceZone : source.getZones()) {
            for (int destinationZone : destination.getZones()) {
                minFare = Math.min(minFare, calculate(sourceZone, destinationZone));
            }
        }

        return minFare;
    }

    private double calculate(int sourceZone, int destinationZone) {
        if (sourceZone == 1 && destinationZone == 1) {
            return 2.50;
        }

        if (sourceZone == destinationZone) {
            return 2.00; // one zone outside zone 1
        }

        int zonesTravelled = Math.abs(sourceZone - destinationZone) + 1;

        if (zonesTravelled == 2) {
            return (sourceZone == 1 || destinationZone == 1) ? 3.00 : 2.25;
        }

        return 3.20; // 3+ zones
    }
}
