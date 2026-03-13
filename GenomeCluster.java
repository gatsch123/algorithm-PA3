import java.util.*;

public class GenomeCluster {
    public Map<String, Genome> genomeMap = new HashMap<>();
    public Map<String, List<String>> undirectedGraph = new HashMap<>();

    public void addGenome(Genome genome) {
        genomeMap.put(genome.id, genome);
        undirectedGraph.putIfAbsent(genome.id, new ArrayList<>());
    }

    public boolean contains(String genomeId) {
        return genomeMap.containsKey(genomeId);
    }

    public Genome getMinEvolutionGenome() {
        return genomeMap.values().stream().min(Comparator.comparingInt(g -> g.evolutionFactor)).orElse(null);
    }

    public int dijkstra(String startId, String endId) {

        if (!contains(startId) || !contains(endId)) {
            return -1;
        }

        Map<String, Integer> distances = new HashMap<>();
        for (String id : genomeMap.keySet()) {
            distances.put(id, Integer.MAX_VALUE);
        }
        distances.put(startId, 0);

        PriorityQueue<Node> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(n -> n.distance));
        priorityQueue.add(new Node(startId, 0));

        Set<String> visitedNodes = new HashSet<>();

        while (!priorityQueue.isEmpty()) {
            Node current = priorityQueue.poll();
            String currentId = current.id;
            if (visitedNodes.contains(currentId)) {
                continue;
            }

            visitedNodes.add(currentId);

            if (currentId.equals(endId)) {
                return distances.get(endId);
            }

            Genome currentGenome = genomeMap.get(currentId);
            for (Genome.Link link : currentGenome.links) {
                String neighborId = link.target;
                int newDistance = distances.get(currentId) + link.adaptationFactor;

                if (newDistance < distances.get(neighborId)) {
                    distances.put(neighborId, newDistance);
                    priorityQueue.add(new Node(neighborId, newDistance));
                }
            }
        }

        return -1;
    }

    private static class Node {
        String id;
        int distance;
        public Node(String id, int distance) {
            this.id = id;
            this.distance = distance;
        }
    }
}