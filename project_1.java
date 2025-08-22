package gitproject;
import java.util.*;

class Housekeeper {
    String name;
    String gender;
    boolean present;
    List<String> tasks;

    public Housekeeper(String name, String gender) {
        this.name = name;
        this.gender = gender;
        this.present = false;
        this.tasks = new ArrayList<>();
    }

    public void markPresent() {
        present = true;
    }

    public void clearTasks() {
        tasks.clear();
    }

    public void assignTask(String task) {
        tasks.add(task);
    }

    public boolean isAvailable() {
        return present && tasks.size() <3;
    }

    public void showTasks() {
        System.out.println(name + " (" + gender + "): " + (tasks.isEmpty() ? "No tasks assigned" : tasks));
    }
}

class Task {
    String name;
    int requiredWorkers;
    boolean requiresMale;

    public Task(String name, int requiredWorkers, boolean requiresMale) {
        this.name = name;
        this.requiredWorkers = requiredWorkers;
        this.requiresMale = requiresMale;
    }

    @Override
    public String toString() {
        return name;
    }
}

class ScheduleManager {
    List<Housekeeper> housekeepers;
    List<Task> tasks;

    public ScheduleManager() {
        housekeepers = new ArrayList<>();
        tasks = new ArrayList<>();
    }

    public void addHousekeeper(String name, String gender) {
        housekeepers.add(new Housekeeper(name, gender));
    }

    public void addTask(String name, int requiredWorkers, boolean requiresMale) {
        tasks.add(new Task(name, requiredWorkers, requiresMale));
    }

    public void takeAttendanceAndAllocateTasks(Map<String, String> fingerprints) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n** Fingerprint Attendance System **");
        System.out.println("Enter fingerprint ID to mark attendance (type 'done' to finish):");

        while (true) {
            String input = scanner.nextLine();
            if (input.equalsIgnoreCase("done")) break;

            boolean found = false;
            for (Housekeeper housekeeper : housekeepers) {
                if (fingerprints.get(housekeeper.name).equals(input)) {
                    housekeeper.markPresent();
                    System.out.println(housekeeper.name + " marked present.");
                    allocateTasksRealTime(housekeeper);
                    housekeeper.showTasks();
                    found = true;
                    break;
                }
            }

            if (!found) {
                System.out.println("Fingerprint id not recognized. Try again.");
            }
        }
    }

    private void allocateTasksRealTime(Housekeeper housekeeper) {
        for (Task task : tasks) {
            int workersAssigned = (int) housekeepers.stream()
                    .filter(h -> h.tasks.contains(task.toString()))
                    .count();

            if (workersAssigned < task.requiredWorkers && housekeeper.isAvailable()) {
                if (task.requiresMale && housekeeper.gender.equals("Male")) {
                    housekeeper.assignTask(task.toString());
                } else if (!task.requiresMale && housekeeper.gender.equals("Female")) {
                    housekeeper.assignTask(task.toString());
                }
            }
        }
    }

    public void allocatePendingTasks() {
        // Separate lists for male tasks
        List<Task> maleTasks = new ArrayList<>();
        for (Task task : tasks) {
            if (task.requiresMale) {
                maleTasks.add(task);
            }
        }

        // Allocate tasks to males ensuring one per person
        int maleTaskIndex = 0;
        for (Housekeeper housekeeper : housekeepers) {
            if (housekeeper.gender.equals("Male") && housekeeper.isAvailable() && maleTaskIndex < maleTasks.size()) {
                if (housekeeper.tasks.size() == 0) {
                    // Assign only one male-specific task
                    housekeeper.assignTask(maleTasks.get(maleTaskIndex).toString());
                    maleTaskIndex++;
                }
            }
        }

        // Allocate tasks for females
        for (Task task : tasks) {
            int workersAssigned = (int) housekeepers.stream()
                    .filter(h -> h.tasks.contains(task.toString()))
                    .count();

            for (Housekeeper housekeeper : housekeepers) {
                if (workersAssigned >= task.requiredWorkers) break;

                if (housekeeper.isAvailable()) {
                    if (!task.requiresMale && housekeeper.gender.equals("Female")) {
                        housekeeper.assignTask(task.toString());
                        workersAssigned++;
                    }
                }
            }

            if (workersAssigned < task.requiredWorkers) {
                System.out.println("Task '" + task.name + "' is partially pending. Assigned " + workersAssigned + "/" + task.requiredWorkers);
            }
        }
    }

    public void displaySchedule() {
        System.out.println("\n** Housekeeping Allotment of CEC **");
        for (Housekeeper housekeeper : housekeepers) {
            if (housekeeper.present) {
                housekeeper.showTasks();
            } else {
                System.out.println(housekeeper.name + " (" + housekeeper.gender + "): Absent");
            }
        }
    }
}

public class project_1 {
    public static void main(String[] args) {
        ScheduleManager manager = new ScheduleManager();

        // Add housekeepers
        manager.addHousekeeper("Rajesh", "Male");
        manager.addHousekeeper("Suresh", "Male");
        manager.addHousekeeper("Mahesh", "Male");
        manager.addHousekeeper("Ramesh", "Male");
        String[] femaleNames = { "Anita", "Sunita", "Rekha", "Meena", "Pooja", "Kavita", "Neha", "Lalitha", "Shobha",
                "Deepa", "Manju", "Geeta", "Asha", "Radhika" };
        for (String name : femaleNames) {
            manager.addHousekeeper(name, "Female");
        }

        // Add tasks
        manager.addTask("Mopping and Sweeping - Front Lobby (8:30–10:30)", 8, false);
        manager.addTask("Sweeping - Teaching Block", 1, false);
        manager.addTask("Mopping and Sweeping - Library 1st and 3rd Floor", 2, false);
        manager.addTask("Mopping and Sweeping - Library 2nd Floor", 2, false);
        manager.addTask("Server Block Cleaning (11:30–1:00)", 6, false);
        manager.addTask("Sweeping and Mopping (2:00–3:00)", 4, false);
        manager.addTask("Classroom Cleaning (3:00–4:00)", 4, false);
        manager.addTask("Cabin Cleaning (2 days/week)", 3, false);
        manager.addTask("Toilet Cleaning (3 times/day)", 2, false);
        manager.addTask("Machine Cleaning", 3, true);  // Male-specific task
        manager.addTask("Window and Steel Pillar Cleaning", 3, false);
        manager.addTask("Fan and Light Cleaning", 1, true);    // Male-specific task

        // Fingerprint IDs
        Map<String, String> fingerprints = new HashMap<>();
        int fingerprintId = 1001;
        for (Housekeeper housekeeper : manager.housekeepers) {
            fingerprints.put(housekeeper.name, String.valueOf(fingerprintId++));
        }

        // Attendance and task allocation
        manager.takeAttendanceAndAllocateTasks(fingerprints);
        manager.allocatePendingTasks();
        manager.displaySchedule();
    }
}