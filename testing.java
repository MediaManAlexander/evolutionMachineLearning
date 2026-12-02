import java.io.IOException;
import java.util.ArrayList;

class testing {
    public static void main(String[] args) throws IOException {
        // String targetString = "target";

        // ArrayList<Agent> testList = new ArrayList<Agent>();

        // testList.add(new Agent(targetString, targetString));
        // testList.add(new Agent(targetString, "dsefgr"));
        // testList.add(new Agent(targetString, "tttttt"));
        // testList.add(new Agent(targetString, "rallll"));
        // testList.add(new Agent(targetString, "tarppp"));

        // evolutionMachineLearning.populationList = testList;

        // for (Agent agent : evolutionMachineLearning.bestPerformersSelection(2)) {
        //     System.out.println(agent.genes + " : " + agent.fitness);
        // }

        // NeuronFlow tNetwork = new NeuronFlow(3, 2, 3, -1);
        
        // tNetwork.saveToJson("test.json");
        
        NeuronFlow tNetwork = new NeuronFlow("test.json");
        double[] predictions = tNetwork.predict(new double[] {2, 3, 3});
    
        for (double prediction : predictions) {
            System.out.println(prediction);
        }
    }
}
