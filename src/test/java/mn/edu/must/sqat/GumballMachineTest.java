package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    // === Эхлэлийн 2 ===
    @Test void constructor_positive_to_IDLE() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test void constructor_zero_to_SOLD_OUT() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    // === IDLE (4) ===
    @Test void idle_insertCoin_to_READY() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
    }

    @Test void idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test void idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void idle_refill_positive() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    @Test void idle_refill_nonPositive_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.refill(0));
        assertEquals(3, m.getGumballs());
        assertEquals(GumballMachine.State.IDLE, m.getState());
    }

    // === READY (5) ===
    @Test void ready_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.insertCoin());
        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
    }

    @Test void ready_ejectCoin_to_IDLE() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test void ready_turnCrank_moreThanOne_to_IDLE() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test void ready_turnCrank_lastGumball_to_SOLD_OUT() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        // ⚠️ hasCoin-ийг ЗОРИУД шалгахгүй — алдаа энд нуугдана
    }

    @Test void ready_refill_positive() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.refill(2));
        assertEquals(GumballMachine.State.READY, m.getState());
        assertEquals(5, m.getGumballs());
    }

    @Test void ready_refill_nonPositive_ignored() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.refill(-1));
        assertEquals(3, m.getGumballs());
    }

    // === SOLD_OUT (4) ===
    @Test void soldOut_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test void soldOut_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
    }

    @Test void soldOut_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getDispensed());
    }

    @Test void soldOut_refill_positive_to_IDLE() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(3));
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test void soldOut_refill_nonPositive_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.refill(0));
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }
    // === D1: Регресс тест — сөрөг жишээг энгийн JUnit тест болгов ===
    @Test
    void regression_counterexample_insertCoin_turnCrank_leavesHasCoinTrue() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin(), "I3 зөрчигдсөн: SOLD_OUT үед hasCoin=false байх ёстой");
    }
}
