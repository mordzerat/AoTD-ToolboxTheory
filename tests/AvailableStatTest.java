package data.kaysaar.aotd.tot.scripts.commoditydata;

import com.fs.starfarer.api.combat.MutableStatWithTempMods;
import com.fs.starfarer.api.util.IntervalUtil;
import java.lang.reflect.Field;
import java.util.Random;

/** Temporary modifiers must end on exactly the same campaign step as with the original timer. */
public class AvailableStatTest {
    /** The update used before the timer moved into AoTDAvailableStat. */
    static class Original {
        final MutableStatWithTempMods available = new MutableStatWithTempMods(0f);
        final AoTDExcDefData data = new AoTDExcDefData();
        AoTDAdditionalProdData production = new AoTDAdditionalProdData(0f), demand = new AoTDAdditionalProdData(0f);
        final IntervalUtil timer = new IntervalUtil(0.1f, 0.2f);

        void advance(float days) {
            available.advance(days);
            timer.advance(days);
            boolean flush = timer.intervalElapsed();
            if (flush) {
                if (!data.excess.getMods().isEmpty()) data.excess.advance(timer.getElapsed());
                if (!data.deficit.getMods().isEmpty()) data.deficit.advance(timer.getElapsed());
            }
            demand.advanceIfNeeded(days, flush);
            production.advanceIfNeeded(days, flush);
        }
    }

    static Field field(String name) throws Exception {
        Field f = AoTDAvailableStat.class.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Field supply = field("supplyDemandData"), active = field("hasTemporaryMods");
        Random random = new Random(42);
        int ended = 0;
        for (int run = 0; run < 200; run++) {
            AoTDAvailableStat stat = new AoTDAvailableStat(0f);
            AoTDSupplyDemandData data = new AoTDSupplyDemandData("food");
            supply.set(stat, data);
            Original old = new Original();
            for (int step = 0; step < 3000; step++) {
                if (random.nextInt(400) == 0) {
                    float days = random.nextFloat() * 3f;
                    String id = "mod" + random.nextInt(3);
                    switch (random.nextInt(4)) {
                        case 0 -> { stat.addTemporaryModFlat(days, id, 2f); old.available.addTemporaryModFlat(days, id, 2f); }
                        case 1 -> { data.additionalProduction.addTemporaryModFlat(days, id, "x", 3f, true); old.production.addTemporaryModFlat(days, id, "x", 3f, true); }
                        case 2 -> { data.additionalDemand.addTemporaryModFlatExact(days, id, "x", 4); old.demand.addTemporaryModFlatExact(days, id, "x", 4); }
                        default -> { data.additionalDemand.addTemporaryModPercent(days, id, 5f); old.demand.addTemporaryModPercent(days, id, 5f); }
                    }
                }
                float days = 0.002f + random.nextFloat() * 0.01f;
                int before = old.production.getFlatMods().size() + old.demand.getFlatMods().size();
                stat.advance(days);
                old.advance(days);
                ended += before - old.production.getFlatMods().size() - old.demand.getFlatMods().size();
                check(stat.getFlatMods().keySet().equals(old.available.getFlatMods().keySet()), "available " + step);
                check(data.additionalProduction.getFlatMods().keySet().equals(old.production.getFlatMods().keySet()), "production " + step);
                check(data.additionalDemand.getFlatMods().keySet().equals(old.demand.getFlatMods().keySet()), "demand " + step);
                check(data.additionalDemand.getPercentMods().keySet().equals(old.demand.getPercentMods().keySet()), "percent " + step);
                check(data.additionalProduction.beforeIndustries.equals(old.production.beforeIndustries), "sources " + step);
            }
            for (int step = 0; step < 1000; step++) stat.advance(0.01f);
            check(!active.getBoolean(stat), "The quick path must return once every modifier has ended");
        }
        check(ended > 300, "Too few modifiers ended: " + ended);

        // Excess and deficit are still advanced in batches, and lose no time.
        AoTDAvailableStat stat = new AoTDAvailableStat(0f);
        stat.getData().excess.addTemporaryModFlat(1f, "event", 1f);
        int steps = 0;
        while (!stat.getData().excess.getMods().isEmpty() && steps++ < 1000) stat.advance(0.01f);
        check(steps >= 98 && steps <= 121, "Excess ended after " + steps + " steps of 0.01 days");

        // A modifier that was already there when a save is restored.
        AoTDSupplyDemandData saved = new AoTDSupplyDemandData("food");
        saved.additionalProduction.addTemporaryModFlat(0.5f, "saved", "x", 1f);
        AoTDAvailableStat restored = new AoTDAvailableStat(0f);
        supply.set(restored, saved);
        for (int i = 0; i < 60; i++) restored.advance(0.01f);
        check(saved.additionalProduction.getFlatMods().isEmpty(), "Restored modifier never ended");
        System.out.println("AvailableStatTest passed, " + ended + " modifiers compared");
    }
}
