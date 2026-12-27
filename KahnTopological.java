
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Queue;

/**
 * Queue-based topological sorting (Kahn's Algorithm).
 * Independently implemented from scratch (without using TopologicalX).
 * Time Complexity: O(V + E)
 * Space Complexity: O(V)
 */
public class KahnTopological {
    private Queue<Integer> order;
    private boolean hasCycle;

    public KahnTopological(Digraph G) {
        int V = G.V();
        int[] indegree = new int[V];

        // 1. Her düğümün in-degree (giriş derecesi / kalan ön koşul) sayısını hesapla
        for (int v = 0; v < V; v++) {
            for (int w : G.adj(v)) {
                indegree[w]++;
            }
        }

        // 2. Ön koşulu olmayan (indegree == 0) tüm dersleri kuyruğa ekle
        Queue<Integer> queue = new Queue<>();
        for (int v = 0; v < V; v++) {
            if (indegree[v] == 0) {
                queue.enqueue(v);
            }
        }

        // 3. Kuyruk boşalana kadar dersleri sıraya al ve komşularının in-degree değerini düşür
        order = new Queue<>();
        int count = 0;
        while (!queue.isEmpty()) {
            int v = queue.dequeue();
            order.enqueue(v);
            count++;

            for (int w : G.adj(v)) {
                indegree[w]--;
                if (indegree[w] == 0) {
                    queue.enqueue(w);
                }
            }
        }

        // 4. Tüm düğümler işlenmediyse graf içinde bir döngü (circular prerequisite) vardır
        this.hasCycle = (count != V);
        if (this.hasCycle) {
            this.order = null;
        }
    }

    public boolean hasOrder() {
        return !hasCycle;
    }

    public Iterable<Integer> order() {
        return order;
    }
}