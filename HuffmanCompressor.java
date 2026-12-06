
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.PriorityQueue;

class HuffmanCompressor {
    /**
     * Decode a file that was encoded using Huffman compression given a file containing the used Huffman codes and corresponding values.
     * @param srcFilepath       Filename of the encoded file.
     * @param resFilepath       Filename of the resulting decoded file.
     * @param codesFilepath     Filename of the file that stores the Huffman codes and their values.
     */
    public static void decode(String srcFilepath, String resFilepath, String codesFilepath){
        HashMap<String, Character> recoveredCodes = recoverFreqCodes(codesFilepath);

        decodeFile(srcFilepath, resFilepath, recoveredCodes);
    }


    /**
     * Generate an encoded file and it's code key using Huffman compression. 
     * (OPTIONAL) Displays the compression ratio of this operation.
     * @param srcFilepath           Filename of the source file to be encoded.
     * @param resFilepath           Filename of the resulting encoded file.
     * @param codesFilepath         Filename of the file that stores the Huffman codes and their values.
     * @param showRatio             Toggle displaying the compression ratio after generating the encoded file.
     */
    public static void encode(String srcFilepath, String resFilepath, String codesFilepath, boolean showRatio) {
        HashMap<Character, Node> encodings = generateNodes(srcFilepath);

        Node root = generateHuffmanTree(encodings);

        HashMap<Character, String> codes = generateCodes(new HashMap<>(encodings.size()), root, "");

        // A file with only one distinct character gets an empty code, so give it a 1-bit code instead
        for (char key : codes.keySet()) {
            if (codes.get(key).isEmpty()) {
                codes.put(key, "0");
            }
        }

        createFreqFile(codesFilepath, codes);

        encodeFile(srcFilepath, resFilepath, codes);


        //  Display the compression ratio
        if(showRatio){
            File in = new File(srcFilepath);
            File out = new File(resFilepath);

            if (in.exists() && out.exists()) {
                double compressionRatio = Math.floor(((double)out.length()) / ((double) in.length()) * 10000) / 100 ;
                System.out.println("The compression ratio of the encoding is: " + compressionRatio + "%");
            } else {
                System.out.println("File not found.");
            }
        }
    }


    /**
     * Decode a file that was previously encoded using Huffman compression.
     * @param encodedFile   Filename of the encoded file.
     * @param outputFile    Filename of the outputted recovered file.
     * @param codes         A Hashmap containing the Huffman codes for the encoded file.
     */
    public static void decodeFile(String encodedFile, String outputFile, HashMap<String, Character> codes) {
        String codeBuffer = "";

        try (FileWriter writer = new FileWriter(outputFile)) {
            

            try (BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(encodedFile))) {
                // fr.read(result , result.length);

                byte[] fileBytes = inputStream.readAllBytes();

                if (fileBytes.length < 4) {
                    System.err.println("Encoded file is missing its header.");
                    return;
                }

                // Header: the number of characters to decode
                int remaining = ((fileBytes[0] & 0xFF) << 24) | ((fileBytes[1] & 0xFF) << 16)
                        | ((fileBytes[2] & 0xFF) << 8) | (fileBytes[3] & 0xFF);

                for (int i = 4; i < fileBytes.length && remaining > 0; i++) {
                    // System.out.print(fileBytes[i] + " ");

                    String bits = String.format("%8s", Integer.toBinaryString(fileBytes[i] & 0xFF)).replace(' ', '0');  //TMP 

                    for (int j = 0; j < bits.length() && remaining > 0; j++) {    // Stops before the padding bits
                        codeBuffer += bits.charAt(j);

                        if (codes.get(codeBuffer) != null) {
                            // System.out.print(codes.get(codeBuffer));

                            writer.write(codes.get(codeBuffer));
                            codeBuffer = "";
                            remaining--;
                        }
                    }
                }

            } catch (IOException e) {
                e.printStackTrace();
                System.err.print("Exception occurred when parsing encrypted file.");
            }
            writer.close();
        } catch (IOException e) {
            System.err.println("Exception creating frequency file.");

        }

    }


    /**
     *  Generates a Hashmap that contains Huffman codes and their character values from a file.
     * @param freqFile  Filename of a file containing Huffman codes
     * @return  A Huffman Code-Character Hashmap to be used in decoding.
     */
    public static HashMap<String, Character> recoverFreqCodes(String freqFile) {
        HashMap<String, Character> codes = new HashMap<>();

        try (BufferedReader reader = new BufferedReader( new FileReader(freqFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Split lines by colon and add data back to Hashmap
                int splitIdx = line.indexOf(':');
                codes.put(line.substring(0, splitIdx), (char) Integer.parseInt(line.substring(splitIdx+1)));
            }
        } catch (IOException e) {
            System.err.println("Exception occurred while parsing frequency file.");
        }

        return codes;
    }


    /**
     * Generates an encrypted file using the codes created from Huffman compression.
     * @param inputFile     Filename of the file to be encrypted.
     * @param outputFile    Filename of the outputted encoded file.
     * @param codes         A Hashmap containing the Huffman codes for the encoded file.
     */
    public static void encodeFile(String inputFile, String outputFile, HashMap<Character, String> codes) {
        String byteBuffer = "";

        // Count the characters first, so the decoder knows where the data ends
        // and doesn't read the padding bits in the last byte as characters.
        int charCount = 0;
        try (FileReader counter = new FileReader(inputFile)) {
            while (counter.read() != -1) {
                charCount++;
            }
        } catch (IOException e) {
            System.err.println("Exception parsing input file.");
            return;
        }

        try (FileReader reader = new FileReader(inputFile)) {

            try (BufferedOutputStream outStream = new BufferedOutputStream(new FileOutputStream(outputFile))) {

                // Header: the number of characters, as a 4-byte big-endian integer
                for (int shift = 24; shift >= 0; shift -= 8) {
                    outStream.write((charCount >>> shift) & 0xFF);
                }

                int character;
                while ((character = reader.read()) != -1) {
                    // Add next code to the buffer
                    byteBuffer += codes.get((char) character);

                    // Write bytes to stream when the buffer has more than 8 bits
                    while (byteBuffer.length() >= 8) {
                        String data = byteBuffer.substring(0, 8);

                        // Convert data to binary byte and write to file stream
                        outStream.write((byte) Integer.parseInt(data, 2));

                        // Remove the byte from the buffer
                        byteBuffer = byteBuffer.substring(8);
                    }
                }

                // Pad last byte and write it to the stream
                if (byteBuffer.length() != 0) {
                    while (byteBuffer.length() < 8) {
                        byteBuffer += "0";  // Add trailing zeros to make it 8 bits
                    }
                    outStream.write((byte) Integer.parseInt(byteBuffer, 2));
                }

            } catch (IOException e) {
                System.err.println("Exception constructing encoded output file.");
            }

        } catch (IOException e) {
            System.err.println("Exception parsing input file.");
        }
    }


    /**
     *  Generates a text file that contains lines representing Huffman codes and the character each code represents. Each line is formatted as code:value.
     * @param freqFile  Filename of a file containing Huffman codes
     * @param codes A Hashmap containing the Huffman code and value pairs that will be used for encoding.
     */
    public static void createFreqFile(String freqFile, HashMap<Character, String> codes) {
        try (FileWriter writer = new FileWriter(freqFile)) {
            for (char key : codes.keySet()) {
                writer.write(codes.get(key) + ":" + (int)key + "\n");
            }

            writer.close();
        } catch (IOException e) {
            System.err.println("Exception creating frequency file.");

        }
    }


    /**
     *  Generates a group of Nodes that represent different characters in the provided file, and the frequency at which each character occurs.
     * @param targetFile    Filename of the file to be encoded.
     * @return  A Hashmap of Nodes indexed by the character they represent.
     */
    public static HashMap<Character, Node> generateNodes(String targetFile) {

        HashMap<Character, Node> encodings = new HashMap<>();

        try (FileReader reader = new FileReader(targetFile)) {
            int character;
            while ((character = reader.read()) != -1) {
                char key = (char) character;
                if (encodings.get(key) == null) {
                    encodings.put(key, new Node(key));

                } else {
                    encodings.get(key).addValue();
                }

            }
        } catch (IOException e) {
            // e.printStackTrace();
        }

        return encodings;
    }


    /**
     *  Constructs a Huffman tree by successively removing the two Nodes with lowest frequency, and enqueueing a parent node that references them as children.
     * @param encodings A Hashmap of Nodes indexed by the character they represent.
     * @return The root Node to the generated Huffman tree.
     */
    public static Node generateHuffmanTree(HashMap<Character, Node> encodings) {
        // Create Priority Queue
        NodeComparator comparator = new NodeComparator();
        PriorityQueue<Node> q = new PriorityQueue<>(Math.max(1, encodings.size()), comparator);
        q.addAll(encodings.values());

        while (q.size() > 1) {
            // Get the two nodes with smallest frequency
            Node a = q.poll();
            Node b = q.poll();

            // Create new parent with their sum, and add it back to the queue
            q.add(new Node(a, b));
        }

        // Return root of this tree
        return q.poll();
    }


    /**
     *  A recursive method that generates Huffman codes through walking the Huffman Tree. Walking left adds a '0', and walking right adds a '1'.
     * @param dict  A Hashmap containing the Huffman code and value pairs.
     * @param root  The Node that is currently being visited.
     * @param code  The currently constructed Huffman code at a level in the tree.
     * @return A filled Hashmap containing the Huffman code and value pairs.
     */
    public static HashMap<Character, String> generateCodes(HashMap<Character, String> dict, Node root, String code) {
        // Inorder traversal of the Huffman code tree

        if (root == null) {
            return dict;
        }

        dict = generateCodes(dict, root.left, code + '0');

        if (root.left == null && root.right == null) {
            dict.put(root.value, code);

        }

        dict = generateCodes(dict, root.right, code + '1');

        return dict;
    }



}
