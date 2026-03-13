import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.File;
import java.util.*;

public class AlienFlora {
    private File xmlFile;
    private List<GenomeCluster> clusters;
    private Map<String, Genome> genomeMap;

    public AlienFlora(File xmlFile) {
        this.xmlFile = xmlFile;
        this.clusters = new ArrayList<>();
        this.genomeMap = new HashMap<>();
    }

    public void readGenomes() {
        try {
            Document genomeData = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlFile);
            genomeData.getDocumentElement().normalize();

            NodeList genomeNodes = genomeData.getElementsByTagName("genome");
            for (int i = 0; i < genomeNodes.getLength(); i++) {
                Element genomeElement = (Element) genomeNodes.item(i);
                String genomeId = genomeElement.getElementsByTagName("id").item(0).getTextContent();
                int evolutionFactor = Integer.parseInt(genomeElement.getElementsByTagName("evolutionFactor").item(0).getTextContent());
                genomeMap.put(genomeId, new Genome(genomeId, evolutionFactor));
            }

            for (int i = 0; i < genomeNodes.getLength(); i++) {
                Element genomeElement = (Element) genomeNodes.item(i);
                String sourceId = genomeElement.getElementsByTagName("id").item(0).getTextContent();
                NodeList connections = genomeElement.getElementsByTagName("link");

                for (int j = 0; j < connections.getLength(); j++) {
                    Element linkElement = (Element) connections.item(j);
                    String linkId = linkElement.getElementsByTagName("target").item(0).getTextContent();
                    int adaptationFactor = Integer.parseInt(linkElement.getElementsByTagName("adaptationFactor").item(0).getTextContent());

                    genomeMap.get(sourceId).addLink(linkId, adaptationFactor);
                    genomeMap.get(linkId).addLink(sourceId, adaptationFactor);
                }
            }

            Set<String> visitedGenomes = new HashSet<>();
            for (Genome genome : genomeMap.values()) {
                if (visitedGenomes.contains(genome.id)) {
                    continue;
                }

                GenomeCluster cluster = new GenomeCluster();
                Queue<String> analysisQueue = new LinkedList<>();
                analysisQueue.add(genome.id);
                visitedGenomes.add(genome.id);

                while (!analysisQueue.isEmpty()) {
                    String currentId = analysisQueue.poll();
                    Genome currentGenome = genomeMap.get(currentId);
                    cluster.addGenome(currentGenome);

                    for (Genome.Link link : currentGenome.links) {
                        if (!visitedGenomes.contains(link.target)) {
                            visitedGenomes.add(link.target);
                            analysisQueue.add(link.target);
                        }
                    }
                }

                clusters.add(cluster);
            }

            System.out.println("##Start Reading Flora Genomes##");
            System.out.println("Number of Genome Clusters: " + clusters.size());

            List<List<String>> clusterIdList = new ArrayList<>();
            for (GenomeCluster cluster : clusters) {
                List<String> idList = new ArrayList<>(cluster.genomeMap.keySet());
                clusterIdList.add(idList);
            }
            System.out.println("For the Genomes: " + clusterIdList);
            System.out.println("##Reading Flora Genomes Completed##");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void evaluateEvolutions() {
        // TODO:
        // - Parse and process possibleEvolutionPairs
        // - Find min evolution genome in each cluster
        // - Calculate and print evolution factors
        try {
            Document genomeData = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlFile);
            genomeData.getDocumentElement().normalize();

            System.out.println("##Start Evaluating Possible Evolutions##");

            Element evolutionPairsElement = (Element) genomeData.getElementsByTagName("possibleEvolutionPairs").item(0);
            NodeList pairNodeList = evolutionPairsElement.getElementsByTagName("pair");

            System.out.println("Number of Possible Evolutions: " + pairNodeList.getLength());

            List<Double> evolutionFactors = new ArrayList<>();
            int validEvolutionCount = 0;

            for (int i = 0; i < pairNodeList.getLength(); i++) {
                Element pairNode = (Element) pairNodeList.item(i);
                String firstId = pairNode.getElementsByTagName("firstId").item(0).getTextContent();
                String secondId = pairNode.getElementsByTagName("secondId").item(0).getTextContent();

                GenomeCluster firstCluster = findCluster(firstId);
                GenomeCluster secondCluster = findCluster(secondId);

                if (firstCluster == null || secondCluster == null || firstCluster == secondCluster) {
                    evolutionFactors.add(-1.0);
                    continue;
                }

                Genome firstMinGenome = firstCluster.getMinEvolutionGenome();
                Genome secondMinGenome = secondCluster.getMinEvolutionGenome();
                double evolutionFactor = (firstMinGenome.evolutionFactor + secondMinGenome.evolutionFactor) / 2.0;
                evolutionFactors.add(evolutionFactor);
                validEvolutionCount++;
            }

            System.out.println("Number of Certified Evolution: " + validEvolutionCount);
            System.out.println("Evolution Factor for Each Evolution Pair: " + evolutionFactors);
            System.out.println("##Evaluated Possible Evolutions##");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void evaluateAdaptations() {
        // TODO:
        // - Parse and process possibleAdaptationPairs
        // - If genomes in same cluster, use Dijkstra to calculate min path
        // - Print adaptation factors
        try {
            Document genomeData = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlFile);
            genomeData.getDocumentElement().normalize();

            System.out.println("##Start Evaluating Possible Adaptations##");

            Element adaptationPairsElement = (Element) genomeData.getElementsByTagName("possibleAdaptationPairs").item(0);
            NodeList pairNodeList = adaptationPairsElement.getElementsByTagName("pair");

            System.out.println("Number of Possible Adaptations: " + pairNodeList.getLength());

            List<Integer> adaptationFactors = new ArrayList<>();
            int validAdaptationCount = 0;

            for (int i = 0; i < pairNodeList.getLength(); i++) {
                Element pairNode = (Element) pairNodeList.item(i);
                String firstId = pairNode.getElementsByTagName("firstId").item(0).getTextContent();
                String secondId = pairNode.getElementsByTagName("secondId").item(0).getTextContent();

                GenomeCluster cluster = findCluster(firstId);

                if (cluster == null || !cluster.contains(secondId)) {
                    adaptationFactors.add(-1);
                }else{
                    int distance = cluster.dijkstra(firstId, secondId);

                    if (distance >= 0) {
                        adaptationFactors.add(distance);
                        validAdaptationCount++;
                    }else{
                        adaptationFactors.add(-1);
                    }
                }
            }

            System.out.println("Number of Certified Adaptations: " + validAdaptationCount);
            System.out.println("Adaptation Factor for Each Adaptation Pair: " + adaptationFactors);
            System.out.println("##Evaluated Possible Adaptations##");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private GenomeCluster findCluster(String genomeId) {
        for (GenomeCluster cluster : clusters) {
            if (cluster.contains(genomeId)) {
                return cluster;
            }
        }
        return null;
    }
}
