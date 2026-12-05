package edu.towson.cosc442.halls7800.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class WeightedTableTest {

    @Test
    void addAndPickHonorRelativeWeights() {
        WeightedTable<String> table = new WeightedTable<String>()
                .add("common", 3)
                .add("rare", 1)
                .add("ignored", 0);

        assertEquals(4, table.totalWeight());
        assertEquals(1, table.weightOf("rare"));
        assertEquals(0, table.weightOf("ignored"));
        assertEquals("common", table.pick(new ScriptedRng(0)));
        assertEquals("rare", table.pick(new ScriptedRng(3)));
        assertEquals(List.of("common", "rare"), table.items());
    }

    @Test
    void negativeWeightAndEmptyPickAreRejected() {
        WeightedTable<String> table = new WeightedTable<>();
        assertThrows(IllegalArgumentException.class, () -> table.add("bad", -1));
        assertTrue(table.isEmpty());
        assertThrows(IllegalStateException.class, () -> table.pick(new ScriptedRng()));
    }

    @Test
    void withoutCopiesWeightsAndIsImmutableFromOutside() {
        WeightedTable<String> table = new WeightedTable<String>().add("a", 2).add("b", 3);
        WeightedTable<String> copy = table.without("a");

        assertEquals(3, copy.totalWeight());
        assertEquals(0, copy.weightOf("a"));
        assertEquals(3, copy.weightOf("b"));
        assertThrows(UnsupportedOperationException.class,
                () -> table.items().add("outside"));
    }
}
