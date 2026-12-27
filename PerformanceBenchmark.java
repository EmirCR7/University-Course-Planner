
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Topological;

import java.util.Random;

/**
 * Benchmarks DFS-based topological sort (algs4 Topological) vs.
 * queue-based topological sort (KahnTopological) across increasing DAG sizes.
 */
public class PerformanceBenchmark {

    public static void main(String[] args) {
        int[] sizes = {50, 100, 500, 1000, 2500, 5000};
        int edgeMultiplier = 3; // E ≈ 3 * V
        int trials = 5;

        System.out.printf("%-10s %-10s %-15s %-15s%n", "V", "E", "DFS (ms)", "Kahn (ms)");
        System.out.println("----------------------------------------------------");

        for (int V : sizes) {
            int E = V * edgeMultiplier;
            Digraph G = generateRandomDAG(V, E, 42L + V);

            // Warm-up (JVM optimization)
            new Topological(G);
            new KahnTopological(G);

            long dfsTotal = 0;
            long kahnTotal = 0;

            for (int t = 0; t < trials; t++) {
                long start = System.nanoTime();
                Topological dfs = new Topological(G);
                dfsTotal += (System.nanoTime() - start);
                if (!dfs.hasOrder()) {
                    throw new IllegalStateException("Generated graph was not a DAG!");
                }

                start = System.nanoTime();
                KahnTopological kahn = new KahnTopological(G);
                kahnTotal += (System.nanoTime() - start);
                if (!kahn.hasOrder()) {
                    throw new IllegalStateException("Generated graph was not a DAG!");
                }
            }

            double dfsMs = (dfsTotal / (double) trials) / 1_000_000.0;
            double kahnMs = (kahnTotal / (double) trials) / 1_000_000.0;

            System.out.printf("%-10d %-10d %-15.4f %-15.4f%n", V, G.E(), dfsMs, kahnMs);
        }
    }

    /**
     * Generates a random DAG with V vertices and up to E directed edges.
     * Adding edges only from smaller index to larger index guarantees no cycles.
     */
    private static Digraph generateRandomDAG(int V, int E, long seed) {
        Digraph G = new Digraph(V);
        Random rand = new Random(seed);
        int added = 0;
        while (added < E) {
            int u = rand.nextInt(V - 1);
            int v = u + 1 + rand.nextInt(V - u - 1);
            G.addEdge(u, v);
            added++;
        }
        return G;
    }
}