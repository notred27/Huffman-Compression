# Huffman-Compression

A Java implementation of Huffman coding that compresses a text file and decodes it again.

## How it works

1. **Count:** read the file and count how often each character appears.
2. **Build the tree:** repeatedly merge the two least frequent nodes (using a priority queue) until one tree remains.
3. **Assign codes:** walk the tree to give each character a bit string. Common characters get short codes and rare ones get long codes.
4. **Write the output:** start with a 4-byte header holding the number of characters, then replace each character with its code and pack the bits into bytes. The last byte is padded with zero bits. The code table is saved to a separate text file, with one `code:character` pair per line.
5. **Decode:** read the code table and the header, then read the packed bits and match them back to characters. Decoding stops after the number of characters in the header, so the padding bits are ignored.

## Run it

You need a JDK. The demo in [`Driver.java`](Driver.java) compresses `alice.txt` (the full text of *Alice's Adventures in Wonderland*), then decodes it again.

```
javac *.java
java Driver
```

| File | Contents |
| --- | --- |
| `out.txt` | The compressed bytes (binary, not readable text) |
| `freq.txt` | The code table needed to decode |
| `recovered.txt` | The decoded result |

The program prints the compression ratio. For `alice.txt` that is **57.65%** (152,173 bytes down to 87,740, including the header). The code table is not counted in that figure.

To use it on your own file, call the two methods in `HuffmanCompressor`:

```java
HuffmanCompressor.encode("input.txt", "out.bin", "codes.txt", true);   // true prints the ratio
HuffmanCompressor.decode("out.bin", "restored.txt", "codes.txt");
```

## Known limitations

- The code table is a separate file, so the output can't be decoded without it.
- This is Huffman compression only. It does not encrypt anything.
- Files are read as text, so it isn't meant for arbitrary binary files.
