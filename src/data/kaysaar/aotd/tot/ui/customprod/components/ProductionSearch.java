package data.kaysaar.aotd.tot.ui.customprod.components;

import ashlib.data.plugins.misc.AshMisc;
import data.kaysaar.aotd.tot.misc.ToolboxJobs;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Search only copied names. Each completion belongs to a single browser request. */
final class ProductionSearch {
    private record Match(int row, String name, boolean contains, int distance) {}

    record Query(List<String> names, String text, int threshold) {
        List<Integer> rank() {
            String needle = text.toLowerCase().trim();
            List<Match> matches = new ArrayList<>();
            for (int row = 0; row < names.size(); row++) {
                String candidate = names.get(row);
                if (candidate == null) continue;
                String name = candidate.toLowerCase();
                boolean contains = name.contains(needle);
                int gap = Math.abs(name.length() - needle.length());
                // The length gap is a lower bound and is exact for substrings.
                if (!contains && gap > threshold) continue;
                int distance = contains ? gap : AshMisc.levenshteinDistance(needle, name);
                if (contains || distance <= threshold) matches.add(new Match(row, name, contains, distance));
            }
            matches.sort(Comparator.comparing(Match::contains).reversed()
                    .thenComparingInt(Match::distance).thenComparing(Match::name));
            return matches.stream().map(Match::row).toList();
        }
    }

    private final Query query;
    private final long start = System.nanoTime();
    private Runnable cancel;
    private List<Integer> matches;
    private boolean failed;

    private ProductionSearch(Query query) {
        this.query = query;
    }

    static ProductionSearch submit(Query query) {
        ProductionSearch request = new ProductionSearch(query);
        request.cancel = ToolboxJobs.submit(query::rank, result -> request.matches = result, error -> request.failed = true);
        return request.cancel == null ? null : request;
    }

    boolean ready() {
        // A campaign transition can suppress both callbacks. Fall back after 100 ms.
        return matches != null || failed || System.nanoTime() - start >= 100_000_000L;
    }

    List<Integer> resultFor(Query current) {
        return current.equals(query) ? matches : null;
    }

    void cancel() {
        cancel.run();
    }

}
