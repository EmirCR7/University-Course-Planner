
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        CoursePlanner planner = new CoursePlanner();
        loadFromFile(planner, "C:\\Users\\Lenovo\\IdeaProjects\\untitled1\\data\\course");

        Scanner sc = new Scanner(System.in);
        while (true) {
            printMenu();
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Course code: ");
                    String code = sc.nextLine();
                    System.out.print("Course name: ");
                    String name = sc.nextLine();
                    System.out.println(planner.addCourse(code, name)
                            ? "Course added." : "Invalid or duplicate course code.");
                    break;
                case "2":
                    System.out.print("Course code to remove: ");
                    String remCode = sc.nextLine();
                    System.out.println(planner.removeCourse(remCode)
                            ? "Course removed." : "Course not found.");
                    break;
                case "3":
                    System.out.print("Prerequisite code: ");
                    String p = sc.nextLine();
                    System.out.print("Target course code: ");
                    String t = sc.nextLine();
                    System.out.println(planner.addPrerequisite(p, t)
                            ? "Prerequisite added." : "Could not add prerequisite (check codes).");
                    break;
                case "4":
                    System.out.print("Prerequisite code: ");
                    String rp = sc.nextLine();
                    System.out.print("Target course code: ");
                    String rt = sc.nextLine();
                    System.out.println(planner.removePrerequisite(rp, rt)
                            ? "Prerequisite removed." : "Prerequisite not found.");
                    break;
                case "5":
                    System.out.print("Course code: ");
                    String queryCode = sc.nextLine();
                    Set<String> prereqs = planner.getPrerequisites(queryCode);
                    if (prereqs == null) {
                        System.out.println("Course not found.");
                    } else if (prereqs.isEmpty()) {
                        System.out.println("No prerequisites.");
                    } else {
                        System.out.println("Prerequisites: " + String.join(", ", prereqs));
                    }
                    break;
                case "6":
                    showOrders(planner);
                    break;
                case "7":
                    List<String> cycle = planner.findCycle();
                    if (cycle == null) {
                        System.out.println("No circular prerequisites detected.");
                    } else {
                        System.out.println("Cycle detected: " + String.join(" -> ", cycle));
                    }
                    break;
                case "8":
                    System.out.print("Enter completed course codes (comma-separated): ");
                    String line = sc.nextLine();
                    Set<String> completed = new HashSet<>();
                    if (!line.trim().isEmpty()) {
                        for (String part : line.split(",")) {
                            completed.add(part.trim());
                        }
                    }
                    List<String> eligible = planner.getEligibleCourses(completed);
                    System.out.println(eligible.isEmpty()
                            ? "No eligible courses right now."
                            : "Eligible courses: " + String.join(", ", eligible));
                    break;
                case "9":
                    planner.printDependencies();
                    break;
                case "10":
                    for (String c : planner.getAllCourseCodes()) {
                        Course course = planner.getCourse(c);
                        System.out.println("  " + course);
                    }
                    break;
                case "0":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void showOrders(CoursePlanner planner) {
        List<String> dfsOrder = planner.getTopologicalOrderDFS();
        List<String> kahnOrder = planner.getTopologicalOrderKahn();

        if (dfsOrder == null || kahnOrder == null) {
            List<String> cycle = planner.findCycle();
            System.out.println("Cannot generate order: circular prerequisite detected!");
            if (cycle != null) {
                System.out.println("Cycle: " + String.join(" -> ", cycle));
            }
            return;
        }
        System.out.println("DFS Topological Order : " + String.join(" -> ", dfsOrder));
        System.out.println("Kahn Topological Order: " + String.join(" -> ", kahnOrder));
    }

    private static void loadFromFile(CoursePlanner planner, String path) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(";");
                if (parts[0].equals("C") && parts.length == 3) {
                    planner.addCourse(parts[1], parts[2]);
                } else if (parts[0].equals("P") && parts.length == 3) {
                    planner.addPrerequisite(parts[1], parts[2]);
                }
            }
            System.out.println("Loaded " + planner.courseCount() + " courses from " + path);
        } catch (IOException e) {
            System.out.println("Warning: could not load " + path + " (" + e.getMessage() + ")");
        }
    }

    private static void printMenu() {
        System.out.println("\n=== University Course Planner ===");
        System.out.println("1. Add course");
        System.out.println("2. Remove course");
        System.out.println("3. Add prerequisite");
        System.out.println("4. Remove prerequisite");
        System.out.println("5. View prerequisites of a course");
        System.out.println("6. Generate valid course order (DFS vs Kahn)");
        System.out.println("7. Detect circular prerequisites");
        System.out.println("8. Check eligible courses");
        System.out.println("9. Display dependency relationships");
        System.out.println("10. List all courses");
        System.out.println("0. Exit");
    }
}