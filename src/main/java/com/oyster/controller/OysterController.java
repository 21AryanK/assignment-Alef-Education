package com.oyster.controller;

import com.oyster.model.Station;
import com.oyster.service.OysterService;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Simulates a REST-style controller layer.
 *
 * Each method represents an HTTP endpoint. The return type uses Map<String, Object>
 * to model what would normally be a JSON response body.
 *
 * Endpoints:
 *   POST /card/topup?amount=30          → { balance }
 *   GET  /card/balance                  → { balance }
 *   GET  /card/transactions             → { transactions }
 *   POST /journey/touch-in/{station}    → { message }
 *   POST /journey/touch-out/{station}   → { fare, balance }
 *   POST /journey/bus                   → { fare, balance }
 */
public class OysterController {

    private final OysterService oysterService;

    public OysterController(OysterService oysterService) {
        this.oysterService = oysterService;
    }

    // ------------------------------------------------------------------ card

    /** POST /card/topup?amount=30 */
    public Map<String, Object> topUp(double amount) {
        oysterService.topUp(amount);
        return response("balance", oysterService.getBalance());
    }

    /** GET /card/balance */
    public Map<String, Object> getBalance() {
        return response("balance", oysterService.getBalance());
    }

    /** GET /card/transactions */
    public Map<String, Object> getTransactions() {
        return response("transactions", oysterService.getTransactions());
    }

    // ------------------------------------------------------------------ journey

    /** POST /journey/touch-in/{station} */
    public Map<String, Object> touchIn(String stationName) {
        Station station = parseStation(stationName);
        oysterService.touchIn(station);
        return response("message", "Journey started from " + station);
    }

    /** POST /journey/touch-out/{station} */
    public Map<String, Object> touchOut(String stationName) {
        Station station = parseStation(stationName);
        double fare = oysterService.touchOut(station);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("fare", fare);
        body.put("balance", oysterService.getBalance());
        return body;
    }

    /** POST /journey/bus */
    public Map<String, Object> takeBus() {
        oysterService.takeBus();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("fare", 1.80);
        body.put("balance", oysterService.getBalance());
        return body;
    }

    // ------------------------------------------------------------------ helpers

    private Station parseStation(String name) {
        try {
            return Station.valueOf(name.toUpperCase().replace(" ", "_").replace("'", ""));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown station: " + name);
        }
    }

    private Map<String, Object> response(String key, Object value) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put(key, value);
        return body;
    }
}
