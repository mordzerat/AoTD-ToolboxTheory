package data.kaysaar.aotd.tot.events;

import data.kaysaar.aotd.tot.misc.ToolboxJobs;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** A single revision of the destinations and volumes recorded in a colony shortage bulletin. */
final class ShortageBulletin {
    record Entry(String marketId, String marketName, int percent, long demand) {}
    record Row(String marketId, String marketName, String description) {}

    private final List<Entry> entries;
    private List<Row> prepared;
    private Runnable cancel;

    ShortageBulletin(List<Entry> entries) {
        this.entries = List.copyOf(entries);
    }

    void prepare() {
        if (prepared != null || cancel != null || entries.isEmpty()) return;
        List<Entry> snapshot = entries;
        cancel = ToolboxJobs.submit(() -> format(snapshot), rows -> prepared = rows, error -> cancel = null);
    }

    void cancel() {
        if (cancel != null) cancel.run();
        cancel = null;
    }

    List<Row> rows() {
        cancel();
        if (prepared == null) prepared = format(entries);
        return prepared;
    }

    private static List<Row> format(List<Entry> entries) {
        return entries.stream().sorted(Comparator.comparing(Entry::marketName, String.CASE_INSENSITIVE_ORDER))
                .map(entry -> new Row(entry.marketId, entry.marketName,
                        "surplus + " + entry.percent + "% (" + String.format(Locale.US, "%,d", entry.demand) + " units)"))
                .toList();
    }
}
