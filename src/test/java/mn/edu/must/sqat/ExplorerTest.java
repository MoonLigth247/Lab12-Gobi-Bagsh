package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ExplorerTest {

    enum Event { INSERT_COIN, EJECT_COIN, TURN_CRANK, REFILL_2 }

    static final Event[] EVENTS = Event.values();
    static final int[] INITIAL_GUMBALLS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    record Violation(int initial, List<Event> trace, String invariant) {}

    static boolean apply(GumballMachine m, Event e) {
        return switch (e) {
            case INSERT_COIN -> m.insertCoin();
            case EJECT_COIN  -> m.ejectCoin();
            case TURN_CRANK  -> m.turnCrank();
            case REFILL_2    -> m.refill(2);
        };
    }

    static String checkInvariants(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1: gumballs >= 0";
        boolean soldOut = m.getState() == GumballMachine.State.SOLD_OUT;
        if (soldOut != (m.getGumballs() == 0)) return "I2: SOLD_OUT <=> gumballs==0";
        boolean ready = m.getState() == GumballMachine.State.READY;
        if (m.hasCoin() != ready) return "I3: hasCoin <=> READY";
        return null;
    }

    @Test
    void exploreAllShortSequences() {
        int total = 0;
        int violations = 0;
        Violation shortest = null;

        // Iterative deepening: гүн 0..MAX_DEPTH
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            for (int init : INITIAL_GUMBALLS) {
                for (List<Event> trace : allSequences(depth)) {
                    GumballMachine m = new GumballMachine(init);
                    for (Event e : trace) apply(m, e);
                    total++;
                    String inv = checkInvariants(m);
                    if (inv != null) {
                        violations++;
                        if (shortest == null) {
                            shortest = new Violation(init, List.copyOf(trace), inv);
                        }
                    }
                }
            }
        }

        System.out.println("=== Bounded Model Checker ===");
        System.out.println("Max depth: " + MAX_DEPTH);
        System.out.println("Initial gumballs: " + Arrays.toString(INITIAL_GUMBALLS));
        System.out.println("Events: " + Arrays.toString(EVENTS));
        System.out.println("Total sequences executed: " + total);
        System.out.println("Violations: " + violations);

        if (shortest != null) {
            System.out.println("Shortest counterexample:");
            System.out.println("  initial = " + shortest.initial);
            System.out.println("  trace   = " + shortest.trace);
            System.out.println("  violated= " + shortest.invariant);
        } else {
            System.out.println("No violations found up to depth " + MAX_DEPTH);
        }

        // 3 * (4^0 + 4^1 + ... + 4^5) = 3 * 1365 = 4095
        assertEquals(4095, total, "Нийт гүйцэтгэлийн тоо 4095 байх ёстой");
        assertEquals(0, violations, "Инвариант зөрчил олдсон: " + (shortest != null ? shortest : ""));
    }

    static List<List<Event>> allSequences(int depth) {
        List<List<Event>> result = new ArrayList<>();
        build(new ArrayList<>(), depth, result);
        return result;
    }

    static void build(List<Event> prefix, int remaining, List<List<Event>> out) {
        if (remaining == 0) {
            out.add(new ArrayList<>(prefix));
            return;
        }
        for (Event e : EVENTS) {
            prefix.add(e);
            build(prefix, remaining - 1, out);
            prefix.remove(prefix.size() - 1);
        }
    }
}
