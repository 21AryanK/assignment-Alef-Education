package com.oyster;

import com.oyster.controller.OysterController;
import com.oyster.repository.InMemoryRepository;
import com.oyster.service.FareCalculatorService;
import com.oyster.service.OysterService;

import java.util.Map;

/**
 * Wires up the application and runs the required scenario:
 *
 *   1. Load card with £30
 *   2. Tube: Holborn → Earl's Court       (£2.50)
 *   3. Bus:  Earl's Court → Chelsea       (£1.80)
 *   4. Tube: Earl's Court → Hammersmith   (£2.00)
 *
 * Expected final balance: £23.70
 */
public class Main {

    public static void main(String[] args) {
        // Wire up dependencies (Spring would handle this via @Autowired in a real app)
        InMemoryRepository repository     = new InMemoryRepository(0);
        FareCalculatorService fareCalc    = new FareCalculatorService();
        OysterService oysterService       = new OysterService(repository, fareCalc);
        OysterController controller       = new OysterController(oysterService);

        System.out.println("=== Oyster Card System ===\n");

        // POST /card/topup?amount=30
        print("POST /card/topup?amount=30", controller.topUp(30.00));

        System.out.println();

        // Journey 1 — Tube: Holborn → Earl's Court
        System.out.println("// Journey 1: Tube  Holborn → Earl's Court");
        print("POST /journey/touch-in/HOLBORN",     controller.touchIn("HOLBORN"));
        print("POST /journey/touch-out/EARLS_COURT", controller.touchOut("EARLS_COURT"));

        System.out.println();

        // Journey 2 — Bus: Earl's Court → Chelsea
        System.out.println("// Journey 2: Bus   328 Earl's Court → Chelsea");
        print("POST /journey/bus", controller.takeBus());

        System.out.println();

        // Journey 3 — Tube: Earl's Court → Hammersmith
        System.out.println("// Journey 3: Tube  Earl's Court → Hammersmith");
        print("POST /journey/touch-in/EARLS_COURT",   controller.touchIn("EARLS_COURT"));
        print("POST /journey/touch-out/HAMMERSMITH",  controller.touchOut("HAMMERSMITH"));

        System.out.println();

        // GET /card/balance
        print("GET /card/balance", controller.getBalance());
        System.out.println("\nExpected: £23.70  (£30.00 - £2.50 - £1.80 - £2.00)");

        System.out.println("\n--- Transaction history ---");
        controller.getTransactions()
                  .get("transactions")
                  .toString()
                  .lines()
                  .forEach(System.out::println);
    }

    private static void print(String endpoint, Map<String, Object> response) {
        System.out.printf("  %-45s → %s%n", endpoint, response);
    }
}
