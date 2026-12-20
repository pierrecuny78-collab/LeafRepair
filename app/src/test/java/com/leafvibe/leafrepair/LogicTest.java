package com.leafvibe.leafrepair;
import org.junit.Test;
import static org.junit.Assert.*;
public class LogicTest {
    @Test public void guidesCountAndAreas() {
        assertEquals(48, Logic.GUIDES.length);
        for (String a : Logic.AREAS) {
            int n = 0; for (String[] g : Logic.GUIDES) if (g[0].equals(a)) n++;
            assertEquals(a, 6, n);
        }
        for (String[] g : Logic.GUIDES) {
            assertEquals(8, g.length);
            for (String f : g) assertFalse(f.trim().isEmpty());
        }
    }
    @Test public void searchAccentInsensitive() {
        assertFalse(Logic.searchGuides("batterie", "Toutes").isEmpty());
        assertFalse(Logic.searchGuides("electromenager vidange", "Toutes").isEmpty());
        assertTrue(Logic.searchGuides("zzzzqqq", "Toutes").isEmpty());
        assertEquals(6, Logic.searchGuides("", "Automobile").size());
    }
    @Test public void obdKnownAndStructure() {
        assertEquals(40, Logic.obdCount());
        assertTrue(Logic.obd("p0301").contains("cylindre 1"));
        assertTrue(Logic.obd("P9999").contains("spécifique constructeur"));
        assertTrue(Logic.obd("U0100").contains("communication"));
        assertTrue(Logic.obd("").contains("Saisissez"));
    }
    @Test public void totalCostsOldFormat() {
        String h = "01/01/2026 — Galaxy : écran | Coût : 89,90 €\nDiagnostic sans coût\n02/01/2026 — PC : SSD | Coût : 60 €";
        assertEquals(149.90, Logic.totalCosts(h), 0.001);
        assertEquals(0.0, Logic.totalCosts(""), 0.001);
    }
    @Test public void matchesMultiWord() {
        assertTrue(Logic.matches("Lave-linge qui ne vidange pas", "lave vidange"));
        assertFalse(Logic.matches("Lave-linge", "lave four"));
    }
}
