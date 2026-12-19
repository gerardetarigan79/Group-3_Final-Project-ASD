package src;
import java.util.ArrayList;

class LibraryGraph {
    static final int INFINITY = Integer.MAX_VALUE;

    int[][] matrix;     // walking time in seconds, 0 = no edge
    String[] names;
    int[] aisleOf;      // aisle number of each node, 0 = Entrance or a junction
    int[] dist;
    int[] prev;
    boolean[] visited;
    int startIndex;

    LibraryGraph(String[] nodeNames, int[] nodeAisles){
        names = nodeNames;
        aisleOf = nodeAisles;
        matrix = new int[names.length][names.length];
        dist = new int[names.length];
        prev = new int[names.length];
        visited = new boolean[names.length];
        startIndex = -1;
    }

    // Undirected edge, so it is stored both ways. O(1)
    public void addEdge(int from, int to, int time){
        matrix[from][to] = time;
        matrix[to][from] = time;
    }

    // Shelf rows can't be walked through, so no edge may join stops on two different aisles.
    // Prints the first bad edge and returns false. O(V^2)
    public boolean validateNoShelfCrossing(){
        for(int i = 0; i < names.length; i++){
            for(int j = i + 1; j < names.length; j++){
                if(matrix[i][j] > 0 && aisleOf[i] != 0 && aisleOf[j] != 0 && aisleOf[i] != aisleOf[j]){
                    System.out.println("Map error: " + names[i] + " - " + names[j]
                            + " crosses a shelf row (aisle " + aisleOf[i] + " to aisle " + aisleOf[j] + ").");
                    return false;
                }
            }
        }
        return true;
    }

    // Finds a location by name (trimmed, case-insensitive). Returns -1 if not found. O(V)
    public int findNodeIndex(String name){
        if(name == null){
            return -1;
        }
        String wanted = name.trim();
        for(int i = 0; i < names.length; i++){
            if(names[i].equalsIgnoreCase(wanted)){
                return i;
            }
        }
        return -1;
    }

    public String listLocations(){
        String text = "";
        for(int i = 0; i < names.length; i++){
            if(i > 0){
                text += ", ";
            }
            text += names[i];
        }
        return text;
    }

    // Dijkstra: shortest walking time from start to every node. O(V^2)
    public void dijkstra(int start){
        for(int i = 0; i < names.length; i++){
            dist[i] = INFINITY;
            prev[i] = -1;
            visited[i] = false;
        }
        dist[start] = 0;
        startIndex = start;

        for(int round = 0; round < names.length; round++){
            int current = findClosestUnvisited();
            if(current == -1){
                break; // every node left is unreachable
            }
            visited[current] = true;

            for(int next = 0; next < names.length; next++){
                int time = matrix[current][next];
                if(time > 0 && !visited[next] && dist[current] + time < dist[next]){
                    dist[next] = dist[current] + time;
                    prev[next] = current;
                }
            }
        }
    }

    // Unvisited node with the smallest distance, or -1 if none is reachable. O(V)
    private int findClosestUnvisited(){
        int best = -1;
        for(int i = 0; i < names.length; i++){
            if(!visited[i] && dist[i] != INFINITY && (best == -1 || dist[i] < dist[best])){
                best = i;
            }
        }
        return best;
    }

    public boolean isReachable(int target){
        return dist[target] != INFINITY;
    }

    // Rebuilds the path from prev[] and prints every hop and the total. O(V)
    public void getRoute(int target){
        String indent = "               ";
        if(startIndex == -1){
            System.out.println("no route computed yet");
            return;
        }
        if(!isReachable(target)){
            System.out.println("unreachable - a pathway is closed, no open path between " + names[startIndex] + " and " + names[target]);
            return;
        }
        if(target == startIndex){
            System.out.println("you are already at " + names[target] + " (0 s)");
            return;
        }

        ArrayList<Integer> path = buildPath(target);

        String line = names[path.get(0)];
        int width = "Total walking time".length();
        for(int i = 1; i < path.size(); i++){
            line += " -> " + names[path.get(i)];
            String hop = names[path.get(i - 1)] + " -> " + names[path.get(i)];
            if(hop.length() > width){
                width = hop.length();
            }
        }
        System.out.println(line);

        for(int i = 1; i < path.size(); i++){
            int from = path.get(i - 1);
            int to = path.get(i);
            String hop = names[from] + " -> " + names[to];
            System.out.printf("%s%-" + width + "s : %d s%n", indent, hop, matrix[from][to]);
        }
        System.out.printf("%s%-" + width + "s : %d s%n", indent, "Total walking time", dist[target]);
    }

    // Walks prev[] back from the target, then reverses it into start -> target order
    private ArrayList<Integer> buildPath(int target){
        ArrayList<Integer> backwards = new ArrayList<Integer>();
        int current = target;
        while(current != -1){
            backwards.add(current);
            current = prev[current];
        }
        ArrayList<Integer> path = new ArrayList<Integer>();
        for(int i = backwards.size() - 1; i >= 0; i--){
            path.add(backwards.get(i));
        }
        return path;
    }
}
