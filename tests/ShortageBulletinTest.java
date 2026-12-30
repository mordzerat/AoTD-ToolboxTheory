package data.kaysaar.aotd.tot.events;

import data.kaysaar.aotd.tot.ui.customprod.components.ProductionSearchTest;
import java.util.List;

public class ShortageBulletinTest {
    public static void main(String[] args) throws Exception {
        var entries = List.of(new ShortageBulletin.Entry("1", "Zeta", 10, 20),
                new ShortageBulletin.Entry("2", "alpha", 4, 1452),
                new ShortageBulletin.Entry("3", "Alpha", 2, 5));
        var bulletin = new ShortageBulletin(entries);
        bulletin.prepare();
        var rows = bulletin.rows();
        assert rows.stream().map(ShortageBulletin.Row::marketId).toList().equals(List.of("2", "3", "1"));
        assert rows.get(0).description().equals("surplus + 4% (1,452 units)");
        assert rows == bulletin.rows();
        if (args.length == 0) return;
        var frame = ProductionSearchTest.campaign();
        var replaced = new ShortageBulletin(entries.subList(0, 1));
        replaced.prepare();
        replaced.cancel();
        var single = new ShortageBulletin(entries.subList(0, 1));
        single.prepare();
        single.prepare();
        var current = new ShortageBulletin(entries);
        current.prepare();
        // Inspect completion before rows() can perform its synchronous fallback.
        var prepared = ShortageBulletin.class.getDeclaredField("prepared");
        prepared.setAccessible(true);
        for (int i = 0; i < 2000 && (prepared.get(current) == null || prepared.get(single) == null); i++) {
            frame.advance(0);
            Thread.sleep(1);
        }
        assert rows.equals(prepared.get(current));
        assert List.of(rows.get(2)).equals(prepared.get(single));
        assert prepared.get(replaced) == null : "obsolete revision delivered";
        var immediate = new ShortageBulletin(entries);
        immediate.prepare();
        assert rows.equals(immediate.rows());
    }
}
