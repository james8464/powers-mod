import com.google.gson.Gson;
import com.powers.progression.*;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.util.*;

// Run from the project root with main classes and Gson on the classpath.
class RankBenchmark {
    private static volatile RankProfile sink;

    public static void main(String[] args) throws Exception {
        var json = Files.readString(Path.of("src/main/resources/data/powers/ranks/light.json"));
        var graph = new RankGraph(List.of(new Gson().fromJson(json, RankNode[].class)));
        var progress = RankProgress.migrateLegacy(graph, 10);
        var service = new RankProfileService();
        var bean = ManagementFactory.getPlatformMXBean(com.sun.management.ThreadMXBean.class);
        for (int pass = 0; pass < 7; pass++) {
            int operations = 100_000;
            long before = bean.getCurrentThreadAllocatedBytes();
            long start = System.nanoTime();
            for (int i = 0; i < operations; i++) {
                var snapshot = new RankProgress(new LinkedHashSet<>(progress.completed()), progress.focus());
                sink = service.profile(graph, snapshot);
            }
            long elapsed = System.nanoTime() - start;
            long allocated = bean.getCurrentThreadAllocatedBytes() - before;
            if (!progress.focus().equals(sink.focus())) throw new AssertionError(sink);
            if (pass >= 2) System.out.printf(Locale.ROOT, "%.1f ns/op %.1f bytes/op%n",
                    elapsed / (double) operations, allocated / (double) operations);
        }
    }
}
