package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ItemCategoryTest {

    @Test
    void everyCategoryHasGlyphAndColor() {
        for (ItemCategory category : ItemCategory.values()) {
            assertTrue(category.glyph() != '\0');
            assertTrue(category.color().startsWith("#"));
        }
    }
}
