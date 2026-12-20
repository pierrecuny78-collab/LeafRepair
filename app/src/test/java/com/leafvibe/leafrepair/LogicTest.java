package com.leafvibe.leafrepair;
import org.junit.Test;
import static org.junit.Assert.*;
public class LogicTest {
    @Test public void guidesCountAndAreas() {
        assertEquals(64, Logic.GUIDES.length);
        for (String a : Logic.AREAS) {
            int n = 0; for (String[] g : Logic.GUIDES) if (g[0].equals(a)) n++;
            assertEquals(a, 8, n);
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
        assertEquals(8, Logic.searchGuides("", "Automobile").size());
    }
    @Test public void obdKnownAndStructure() {
        assertEquals(60, Logic.obdCount());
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
    @Test public void calculatorsAndStats() {
        double[] v = Logic.ohm(12, Double.NaN, 4);
        assertEquals(3.0, v[1], 0.001); assertEquals(36.0, v[3], 0.001);
        assertEquals(6.0, Logic.fuelPer100(30, 500), 0.001);
        assertEquals(5.0, Logic.divider(10, 1000, 1000), 0.001);
        assertEquals(50.0, Logic.torqueNm(100, 0.5), 0.001);
        double[] cs = Logic.costStats("a | Coût : 10 €\nb | Coût : 30 €");
        assertEquals(40.0, cs[0], 0.001); assertEquals(2.0, cs[1], 0.001);
        assertEquals(20.0, cs[2], 0.001); assertEquals(30.0, cs[3], 0.001);
        assertTrue(Logic.danger("batterie gonflée"));
        assertFalse(Logic.danger("écran rayé"));
        assertNotNull(Logic.guideOfDay(20000));
        assertTrue(Logic.obd("P0016").contains("distribution"));
    }
    @Test public void matchesMultiWord() {
        assertTrue(Logic.matches("Lave-linge qui ne vidange pas", "lave vidange"));
        assertFalse(Logic.matches("Lave-linge", "lave four"));
    }
}
