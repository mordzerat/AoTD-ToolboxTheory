package data.kaysaar.aotd.tot.misc;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Optional Jobs API 1 bridge. A null handle means the caller must use its local path. */
public final class ToolboxJobs {
    private ToolboxJobs() {}

    public static <T> Runnable submit(Callable<T> work, Consumer<T> success, Consumer<Throwable> failure) {
        try {
            return Bridge.submit(work, success, failure);
        } catch (LinkageError unavailable) {
            return null;
        }
    }

    private static final class Bridge {
        static <T> Runnable submit(Callable<T> work, Consumer<T> success, Consumer<Throwable> failure) {
            if (xcore.XCoreJobs.apiVersion() != 1) return null;
            return xcore.XCoreJobs.trySubmit("aotd_theory_of_toolbox", work, success, failure)
                    .<Runnable>map(job -> job::cancel).orElse(null);
        }
    }
}
