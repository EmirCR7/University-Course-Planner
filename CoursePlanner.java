import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DirectedCycle;
import edu.princeton.cs.algs4.LinearProbingHashST;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.Topological;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages courses, prerequisites, cycle detection, topological ordering,
 * and course eligibility checks using Princeton algs4 data structures.
 */
public class CoursePlanner {
    private final LinearProbingHashST<String, Course> courses = new LinearProbingHashST<>();
    // courseCode -> set of prerequisite courseCodes (prereq -> course edge)
    private final LinearProbingHashST<String, Set<String>> prerequisites = new LinearProbingHashST<>();

    private LinearProbingHashST<String, Integer> codeToIndex;
    private String[] indexToCode;

    public boolean addCourse(String code, String name) {
        String key = normalize(code);
        if (key.isEmpty() || courses.contains(key)) {
            return false;
        }
        courses.put(key, new Course(key, name));
        prerequisites.put(key, new HashSet<>());
        return true;
    }

    public boolean removeCourse(String code) {
        String key = normalize(code);
        if (!courses.contains(key)) {
            return false;
        }
        courses.delete(key);
        prerequisites.delete(key);

        // Diğer derslerin ön koşul listesinden de sil
        for (String other : courses.keys()) {
            prerequisites.get(other).remove(key);
        }
        return true;
    }

    public boolean addPrerequisite(String prereqCode, String courseCode) {
        String p = normalize(prereqCode);
        String c = normalize(courseCode);
        if (!courses.contains(p) || !courses.contains(c) || p.equals(c)) {
            return false;
        }
        return prerequisites.get(c).add(p);
    }

    public boolean removePrerequisite(String prereqCode, String courseCode) {
        String p = normalize(prereqCode);
        String c = normalize(courseCode);
        if (!prerequisites.contains(c)) {
            return false;
        }
        return prerequisites.get(c).remove(p);
    }

    public Set<String> getPrerequisites(String courseCode) {
        String c = normalize(courseCode);
        if (!prerequisites.contains(c)) {
            return null;
        }
        return new HashSet<>(prerequisites.get(c));
    }

    public Iterable<String> getAllCourseCodes() {
        return courses.keys();
    }

    public Course getCourse(String code) {
        return courses.get(normalize(code));
    }

    public int courseCount() {
        return courses.size();
    }

    /**
     * Builds an algs4 Digraph where an edge u -> v means "u must be taken before v".
     */
    public Digraph buildDigraph() {
        codeToIndex = new LinearProbingHashST<>();
        int n = courses.size();
        indexToCode = new String[n];

        int idx = 0;
        for (String code : courses.keys()) {
            codeToIndex.put(code, idx);
            indexToCode[idx] = code;
            idx++;
        }

        Digraph G = new Digraph(n);
        for (String course : courses.keys()) {
            int to = codeToIndex.get(course);
            for (String prereq : prerequisites.get(course)) {
                int from = codeToIndex.get(prereq);
                G.addEdge(from, to);
            }
        }
        return G;
    }

    public List<String> findCycle() {
        Digraph G = buildDigraph();
        DirectedCycle finder = new DirectedCycle(G);
        if (!finder.hasCycle()) {
            return null;
        }
        List<String> cycle = new ArrayList<>();
        for (int v : finder.cycle()) {
            cycle.add(indexToCode[v]);
        }
        return cycle;
    }

    public List<String> getTopologicalOrderDFS() {
        Digraph G = buildDigraph();
        Topological topo = new Topological(G);
        if (!topo.hasOrder()) {
            return null;
        }
        List<String> result = new ArrayList<>();
        for (int v : topo.order()) {
            result.add(indexToCode[v]);
        }
        return result;
    }

    public List<String> getTopologicalOrderKahn() {
        Digraph G = buildDigraph();
        KahnTopological kahn = new KahnTopological(G);
        if (!kahn.hasOrder()) {
            return null;
        }
        List<String> result = new ArrayList<>();
        for (int v : kahn.order()) {
            result.add(indexToCode[v]);
        }
        return result;
    }

    public List<String> getEligibleCourses(Set<String> completed) {
        Set<String> done = new HashSet<>();
        for (String c : completed) {
            done.add(normalize(c));
        }

        List<String> eligible = new ArrayList<>();
        for (String course : courses.keys()) {
            if (done.contains(course)) {
                continue;
            }
            if (done.containsAll(prerequisites.get(course))) {
                eligible.add(course);
            }
        }
        return eligible;
    }

    public void printDependencies() {
        Digraph G = buildDigraph();
        for (int v = 0; v < G.V(); v++) {
            Queue<String> unlocks = new Queue<>();
            for (int w : G.adj(v)) {
                unlocks.enqueue(indexToCode[w]);
            }
            System.out.print(indexToCode[v] + " -> ");
            if (unlocks.isEmpty()) {
                System.out.println("(none)");
            } else {
                System.out.println(String.join(", ", unlocks));
            }
        }
    }

    private String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase();
    }
}