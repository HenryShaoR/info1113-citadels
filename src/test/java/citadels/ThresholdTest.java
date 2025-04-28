package citadels;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ThresholdTest {
    @Test
    public void test1() {
        assertEquals(4.0, Threshold.LOWER_RESOURCE.getValue());
    }
    @Test
    public void test2() {
        assertEquals(10.0, Threshold.UPPER_RESOURCE.getValue());
    }
    @Test
    public void test3() {
        assertEquals(2.0, Threshold.BUILD.getValue());
    }
    @Test
    public void test4() {
        assertEquals(4.0, Threshold.REDRAW.getValue());
    }
    @Test
    public void test5() {
        assertEquals(0.8, Threshold.SWAP.getValue());
    }
    @Test
    public void test6() {
        assertEquals(0.5, Threshold.MAGICIAN.getValue());
    }
    @Test
    public void test7() {
        assertEquals(5.0, Threshold.BISHOP.getValue());
    }
    @Test
    public void test8() {
        assertEquals(10.0, Threshold.ARCHITECT.getValue());
    }
}
