public class Driver {

    public static void main(String[] args) {
        String targetFile = "alice.txt";
        String outputFile = "out.txt";
        String recoveredFile = "recovered.txt";
        String freqFile = "freq.txt";

        
        // Encode file
        HuffmanCompressor.encode(targetFile, outputFile, freqFile, true);

        // Decode file
        HuffmanCompressor.decode(outputFile, recoveredFile, freqFile);
        
    }
}
