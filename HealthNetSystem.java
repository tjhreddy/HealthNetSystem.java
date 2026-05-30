import java.util.*;

// =========================================================================
// MODEL CLASSES
// =========================================================================

class Patient {
    int id;
    String name;
    int admissionDateCode; 
    int severity;          // 1 (Low) to 5 (Critical) for priority queuing

    public Patient(int id, String name, int admissionDateCode, int severity) {
        this.id = id;
        this.name = name;
        this.admissionDateCode = admissionDateCode;
        this.severity = severity;
    }

    @Override
    public String toString() {
        return "Patient[ID=" + id + ", Name='" + name + "', AdmissionDay=" + admissionDateCode + ", Severity=" + severity + "]";
    }
}

class Equipment {
    String name;
    int cost;
    int utilityValue;

    public Equipment(String name, int cost, int utilityValue) {
        this.name = name;
        this.cost = cost;
        this.utilityValue = utilityValue;
    }
}

// =========================================================================
// MODULE 1 (M1 - CO1): TREES & BALANCED SEARCH STRUCTURES (AVL Tree)
// =========================================================================

class AVLNode {
    Patient patient;
    int height;
    AVLNode left, right;

    AVLNode(Patient patient) {
        this.patient = patient;
        this.height = 1;
    }
}

class PatientAVLTree {
    private AVLNode root;

    private int height(AVLNode node) {
        return node == null ? 0 : node.height;
    }

    private int getBalance(AVLNode node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private AVLNode rightRotate(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    private AVLNode leftRotate(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    public void insert(Patient patient) {
        root = insertRec(root, patient);
    }

    private AVLNode insertRec(AVLNode node, Patient patient) {
        if (node == null) return new AVLNode(patient);

        if (patient.id < node.patient.id)
            node.left = insertRec(node.left, patient);
        else if (patient.id > node.patient.id)
            node.right = insertRec(node.right, patient);
        else 
            return node; 

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        if (balance > 1 && patient.id < node.left.patient.id) return rightRotate(node);
        if (balance < -1 && patient.id > node.right.patient.id) return leftRotate(node);
        if (balance > 1 && patient.id > node.left.patient.id) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && patient.id < node.right.patient.id) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    public Patient search(int patientId) {
        return searchRec(root, patientId);
    }

    private Patient searchRec(AVLNode node, int id) {
        if (node == null) return null;
        if (node.patient.id == id) return node.patient;
        return id < node.patient.id ? searchRec(node.left, id) : searchRec(node.right, id);
    }

    public void inorderTraversal() {
        inorderRec(root);
    }

    private void inorderRec(AVLNode node) {
        if (node != null) {
            inorderRec(node.left);
            System.out.println("  " + node.patient);
            inorderRec(node.right);
        }
    }
}

// =========================================================================
// MODULE 2 (M2 - CO2): MULTIWAY TREES & RANGE QUERY STRUCTURES (Segment Tree)
// =========================================================================

class InflowSegmentTree {
    int[] tree;
    int n;

    public InflowSegmentTree(int[] dayInflow) {
        this.n = dayInflow.length;
        this.tree = new int[4 * n];
        build(dayInflow, 0, 0, n - 1);
    }

    private void build(int[] arr, int node, int start, int end) {
        if (start == end) {
            tree[node] = arr[start];
            return;
        }
        int mid = start + (end - start) / 2;
        build(arr, 2 * node + 1, start, mid);
        build(arr, 2 * node + 2, mid + 1, end);
        tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
    }

    public int queryRange(int L, int R) {
        if (L < 0 || R >= n || L > R) return 0;
        return queryRec(0, 0, n - 1, L, R);
    }

    private int queryRec(int node, int start, int end, int L, int R) {
        if (R < start || end < L) return 0; 
        if (L <= start && end <= R) return tree[node]; 

        int mid = start + (end - start) / 2;
        int leftSum = queryRec(2 * node + 1, start, mid, L, R);
        int rightSum = queryRec(2 * node + 2, mid + 1, end, L, R);
        return leftSum + rightSum;
    }
}

// =========================================================================
// MODULE 3 (M3 - CO3): GRAPH ALGORITHMS FOR HEALTHCARE NETWORKS
// =========================================================================

class HospitalNetwork {
    private Map<String, List<String>> adjList = new HashMap<>();

    public void addDepartment(String dept) {
        adjList.putIfAbsent(dept, new ArrayList<>());
    }

    public void addWorkflowLink(String from, String to) {
        addDepartment(from);
        addDepartment(to);
        adjList.get(from).add(to);
    }

    public boolean isConnected(String start, String end) {
        if (!adjList.containsKey(start) || !adjList.containsKey(end)) return false;
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String curr = queue.poll();
            if (curr.equals(end)) return true;
            for (String neighbor : adjList.getOrDefault(curr, new ArrayList<>())) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        return false;
    }

    public boolean detectWorkflowLoop() {
        Set<String> visited = new HashSet<>();
        Set<String> recStack = new HashSet<>();
        for (String node : adjList.keySet()) {
            if (dfsLoopCheck(node, visited, recStack)) return true;
        }
        return false;
    }

    private boolean dfsLoopCheck(String node, Set<String> visited, Set<String> recStack) {
        if (recStack.contains(node)) return true;
        if (visited.contains(node)) return false;

        visited.add(node);
        recStack.add(node);

        for (String neighbor : adjList.getOrDefault(node, new ArrayList<>())) {
            if (dfsLoopCheck(neighbor, visited, recStack)) return true;
        }
        recStack.remove(node);
        return false;
    }
}

// =========================================================================
// MODULE 4 (M4 - CO4): SHORTEST PATH OPTIMIZATION (Dijkstra's)
// =========================================================================

class AmbulanceRouter {
    static class Edge {
        int target, weight;
        Edge(int target, int weight) {
            this.target = target;
            this.weight = weight;
        }
    }

    public static int findFastestRoute(Map<Integer, List<Edge>> graph, int source, int destination) {
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        Map<Integer, Integer> distances = new HashMap<>();
        
        pq.add(new int[]{source, 0});
        distances.put(source, 0);

        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int u = current[0];
            int dist = current[1];

            if (u == destination) return dist;
            if (dist > distances.getOrDefault(u, Integer.MAX_VALUE)) continue;

            for (Edge edge : graph.getOrDefault(u, new ArrayList<>())) {
                int v = edge.target;
                int newDist = dist + edge.weight;
                if (newDist < distances.getOrDefault(v, Integer.MAX_VALUE)) {
                    distances.put(v, newDist);
                    pq.add(new int[]{v, newDist});
                }
            }
        }
        return -1; 
    }
}

// =========================================================================
// MODULE 5 (M5 - CO5): ADVANCED SORTING & DATA RANKING (Max-Heap Queue)
// =========================================================================

class EmergencyTriageSystem {
    private PriorityQueue<Patient> triageQueue = new PriorityQueue<>((p1, p2) -> p2.severity - p1.severity);

    public void admitToTriage(Patient p) {
        triageQueue.add(p);
    }

    public Patient treatNextPatient() {
        return triageQueue.poll();
    }

    public boolean isEmpty() {
        return triageQueue.isEmpty();
    }
}

// =========================================================================
// MODULE 6 (M6 - CO6): GREEDY ALGORITHMS & DYNAMIC PROGRAMMING (0/1 Knapsack)
// =========================================================================

class CapitalAllocationEngine {
    public static int optimizeBudget(List<Equipment> catalog, int budget) {
        int n = catalog.size();
        int[][] dp = new int[n + 1][budget + 1];

        for (int i = 1; i <= n; i++) {
            Equipment item = catalog.get(i - 1);
            for (int w = 1; w <= budget; w++) {
                if (item.cost <= w) {
                    dp[i][w] = Math.max(item.utilityValue + dp[i - 1][w - item.cost], dp[i - 1][w]);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }
        return dp[n][budget]; 
    }
}

// =========================================================================
// MAIN INTERACTIVE TERMINAL CONTROLLER
// =========================================================================

public class HealthNetSystem {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // Initializing Persistent Sub-systems
        PatientAVLTree avlTree = new PatientAVLTree();
        HospitalNetwork network = new HospitalNetwork();
        EmergencyTriageSystem triageSystem = new EmergencyTriageSystem();

        System.out.println("==================================================================");
        System.out.println("     WELCOME TO THE HEALTHNET MANAGEMENT INTERACTIVE SYSTEM       ");
        System.out.println("==================================================================");

        while (true) {
            System.out.println("\n--- MAIN CONTROL PANEL ---");
            System.out.println("1. [M1-CO1] Manage Patient Records Database (AVL Tree)");
            System.out.println("2. [M2-CO2] Run Patient Inflow Analytics (Segment Tree Range Query)");
            System.out.println("3. [M3-CO3] Check Department Workflows & Cycles (Graph Operations)");
            System.out.println("4. [M4-CO4] Optimize Critical Ambulance Travel Paths (Dijkstra)");
            System.out.println("5. [M5-CO5] Run Emergency Triage Room Dispatcher (Max-Heap Queue)");
            System.out.println("6. [M6-CO6] Optimize Resource Capital Budget Allocation (0/1 DP)");
            System.out.println("7. Shut Down System Application");
            System.out.print("Select a choice (1-7): ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Clear scanner buffer line

            switch (choice) {
                case 1:
                    System.out.println("\n--- [M1-CO1] AVL DATABASE MANAGER ---");
                    System.out.println("1. Add Patient Record");
                    System.out.println("2. Search Patient by ID");
                    System.out.println("3. Run Complete Database Structural Print (Inorder Traversal)");
                    System.out.print("Choose action: ");
                    int avlChoice = scanner.nextInt();
                    if (avlChoice == 1) {
                        System.out.print("Enter Patient ID (Integer): ");
                        int id = scanner.nextInt();
                        scanner.nextLine();
                        System.out.print("Enter Patient Name: ");
                        String name = scanner.nextLine();
                        System.out.print("Enter Admission Day Offset Code (e.g. 1-7): ");
                        int day = scanner.nextInt();
                        System.out.print("Enter Clinical Triage Severity Index (1-5): ");
                        int sev = scanner.nextInt();
                        avlTree.insert(new Patient(id, name, day, sev));
                        System.out.println("Patient stored and balanced successfully via AVL Tree pointers.");
                    } else if (avlChoice == 2) {
                        System.out.print("Enter Patient ID to Look Up: ");
                        int searchId = scanner.nextInt();
                        Patient p = avlTree.search(searchId);
                        if (p != null) System.out.println("Record Located -> " + p);
                        else System.out.println("Error: Patient ID not found in database.");
                    } else if (avlChoice == 3) {
                        System.out.println("Auditing Inorder Sequence Index Layout:");
                        avlTree.inorderTraversal();
                    }
                    break;

                case 2:
                    System.out.println("\n--- [M2-CO2] INFLOW TIMELINE RANGE MONITOR ---");
                    System.out.print("Enter number of tracking days in your calendar matrix: ");
                    int totalDays = scanner.nextInt();
                    int[] rawTimeline = new int[totalDays];
                    for (int i = 0; i < totalDays; i++) {
                        System.out.print("  Enter patient count volume for Day [" + i + "]: ");
                        rawTimeline[i] = scanner.nextInt();
                    }
                    InflowSegmentTree segTree = new InflowSegmentTree(rawTimeline);
                    System.out.println("Segment Tree compiled seamlessly.");
                    System.out.print("Enter Start Day Index (L): ");
                    int L = scanner.nextInt();
                    System.out.print("Enter End Day Index (R): ");
                    int R = scanner.nextInt();
                    System.out.println("Aggregated range query analytics result: " + segTree.queryRange(L, R) + " patient entries.");
                    break;

                case 3:
                    System.out.println("\n--- [M3-CO3] THE HEALTHCARE WORKFLOW GRAPH NETWORK ---");
                    System.out.println("1. Create New Linked Department Link Connection");
                    System.out.println("2. Validate Path Connection Availability (BFS)");
                    System.out.println("3. Run Cyclic Routing Audit Assessment (DFS)");
                    System.out.print("Select setting: ");
                    int graphChoice = scanner.nextInt();
                    scanner.nextLine();
                    if (graphChoice == 1) {
                        System.out.print("Enter Origin Node Department Name (e.g., ER): ");
                        String from = scanner.nextLine();
                        System.out.print("Enter Destination Department Name (e.g., ICU): ");
                        String to = scanner.nextLine();
                        network.addWorkflowLink(from, to);
                        System.out.println("Linked Route recorded successfully.");
                    } else if (graphChoice == 2) {
                        System.out.print("Enter Starting Node Point: ");
                        String from = scanner.nextLine();
                        System.out.print("Enter Final Target Location: ");
                        String to = scanner.nextLine();
                        System.out.println("Connectivity Status Result: " + network.isConnected(from, to));
                    } else if (graphChoice == 3) {
                        System.out.println("Running structural loop feedback analysis...");
                        System.out.println("Loop/Cycle Detected: " + network.detectWorkflowLoop());
                    }
                    break;

                case 4:
                    System.out.println("\n--- [M4-CO4] CRITICAL AMBULANCE ROAD ROUTER ---");
                    System.out.print("Enter the total amount of road junctions/nodes: ");
                    int nodes = scanner.nextInt();
                    Map<Integer, List<AmbulanceRouter.Edge>> transitMap = new HashMap<>();
                    for (int i = 0; i < nodes; i++) transitMap.put(i, new ArrayList<>());

                    System.out.print("Enter count total of road lane paths connecting them: ");
                    int lanes = scanner.nextInt();
                    for (int i = 0; i < lanes; i++) {
                        System.out.println("Lane Connection Setup [" + i + "]:");
                        System.out.print("  Source Junction ID (0 to " + (nodes - 1) + "): ");
                        System.out.print("  Source Junction ID: ");
                        int u = scanner.nextInt();
                        System.out.print("  Target Destination Junction ID: ");
                        int v = scanner.nextInt();
                        System.out.print("  Travel Weight Cost (in minutes): ");
                        int weight = scanner.nextInt();
                        transitMap.get(u).add(new AmbulanceRouter.Edge(v, weight));
                    }
                    System.out.print("Enter Departure Point Source Junction ID: ");
                    int src = scanner.nextInt();
                    System.out.print("Enter Target Destination Hospital Junction ID: ");
                    int dest = scanner.nextInt();
                    int minTime = AmbulanceRouter.findFastestRoute(transitMap, src, dest);
                    if (minTime != -1) System.out.println("Dijkstra Route calculation complete! Shortest ETA: " + minTime + " minutes.");
                    else System.out.println("Route Alert: Destination is unreachable via current roads.");
                    break;

                case 5:
                    System.out.println("\n--- [M5-CO5] TRIAGE MAX-HEAP PRIORITY DISPATCHER ---");
                    System.out.println("1. Admit Patient to Emergency Queue");
                    System.out.println("2. Dispatch/Treat Next Patient");
                    System.out.print("Selection: ");
                    int triChoice = scanner.nextInt();
                    scanner.nextLine();
                    if (triChoice == 1) {
                        System.out.print("Enter Patient ID: ");
                        int id = scanner.nextInt();
                        scanner.nextLine();
                        System.out.print("Enter Patient Case Title: ");
                        String name = scanner.nextLine();
                        System.out.print("Enter Severity Index Rank (1-5 with 5 being Critical): ");
                        int sev = scanner.nextInt();
                        triageSystem.admitToTriage(new Patient(id, name, 0, sev));
                        System.out.println("Patient pushed into internal Max-Heap triage layout array structures.");
                    } else if (triChoice == 2) {
                        if (!triageSystem.isEmpty()) {
                            System.out.println("Dispatched Immediate Priority Ward Case: " + triageSystem.treatNextPatient());
                        } else {
                            System.out.println("Triage Queue clear. No pending critical incidents.");
                        }
                    }
                    break;

                case 6:
                    System.out.println("\n--- [M6-CO6] FACILITY BUDGET CAPITAL ALLOCATION ---");
                    System.out.print("Enter total number of available procurement equipment catalog line items: ");
                    int itemCount = scanner.nextInt();
                    List<Equipment> items = new ArrayList<>();
                    for (int i = 0; i < itemCount; i++) {
                        scanner.nextLine();
                        System.out.print("  Enter Equipment [" + i + "] description: ");
                        String name = scanner.nextLine();
                        System.out.print("  Enter procurement price/cost constraint units: ");
                        int cost = scanner.nextInt();
                        System.out.print("  Enter expected systemic hospital utility value return (1-100): ");
                        int value = scanner.nextInt();
                        items.add(new Equipment(name, cost, value));
                    }
                    System.out.print("Enter total operational financial capital budget cap limit: ");
                    int cap = scanner.nextInt();
                    int solution = CapitalAllocationEngine.optimizeBudget(items, cap);
                    System.out.println("0/1 Knapsack DP Matrix processing complete!");
                    System.out.println("Maximized baseline asset functional value capability achieved: " + solution);
                    break;

                case 7:
                    System.out.println("\nFinalizing logs. HealthNet Application terminating safely. Goodbye!");
                    scanner.close();
                    System.exit(0);

                default:
                    System.out.println("Invalid option entry! Please input a valid menu item parameter.");
            }
        }
    }
}
