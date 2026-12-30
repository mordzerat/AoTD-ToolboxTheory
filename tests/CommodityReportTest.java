package data.kaysaar.aotd.tot.ui.economy;

import data.kaysaar.aotd.tot.misc.ToolboxJobs;
import data.kaysaar.aotd.tot.ui.customprod.components.ProductionSearchTest;
import java.util.List;

public class CommodityReportTest {
    public static void main(String[] args) throws InterruptedException {
        var report = new CommodityReport(List.of("neutral", "player", "independent"), List.of("food", "ore"),
                List.of(new CommodityReport.Row("player", "food", 12, 5),
                        new CommodityReport.Row("independent", "food", 4, 6),
                        new CommodityReport.Row("neutral", "food", 1, 1),
                        new CommodityReport.Row("other", "ore", 2, 0)),
                List.of(new CommodityReport.Contract("food", 1, false),
                        new CommodityReport.Contract("food", 2, true)));
        String expected = "[AoTD Commodity Data]\nScope\tCommodity\tProduction\tDemand\tNet"
                + "\nSector\tfood\t17\t14\t3\nSector\tore\t2\t0\t2"
                + "\nplayer\tfood\t12\t8\t4\nplayer\tore\t0\t0\t0"
                + "\nindependent\tfood\t4\t6\t-2\nindependent\tore\t0\t0\t0";
        assert expected.equals(report.format()) : report.format();
        if (args.length == 0) return;
        var frame = ProductionSearchTest.campaign();
        String[] result = {null};
        Runnable cancel = ToolboxJobs.submit(report::format, text -> result[0] = text, error -> {
            throw new AssertionError(error);
        });
        assert cancel != null;
        for (int i = 0; i < 2000 && result[0] == null; i++) {
            frame.advance(0);
            Thread.sleep(1);
        }
        assert expected.equals(result[0]);
    }
}
