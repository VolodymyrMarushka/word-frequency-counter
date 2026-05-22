# Word Frequency Application

## Overview
This project provides two implementations of a word frequency analysis application:

- **[Simple Word Frequency App](src/main/java/javatest/app/SimpleWordFrequencyApp.java)**: A straightforward single-threaded solution.
- **[Concurrent Word Frequency App](src/main/java/javatest/app/ConcurrentWordFrequencyApp.java)**: A concurrent, multi-threaded solution designed to handle multiple sources efficiently.

Both applications tokenize input text, count word frequencies, sort results, and report them to the console.

---

## Features
- **[Character Readers](src/main/java/javatest/reader/CharacterReader.java)**: Supports simple and slow readers.
- **[Tokenizers](src/main/java/javatest/tokenizer/WordTokenizer.java)**: Splits text into alphanumeric tokens.
- **[Word Counters](src/main/java/javatest/counter/WordCounter.java)**: Provides single-threaded and concurrent implementations.
- **[Sorting](src/main/java/javatest/sorter/WordFrequencySorter.java)**: Sorts words by frequency descendin/ascending and alphabetically.
- **[Reporting](src/main/java/javatest/report/Reporter.java)**: Outputs results in a tabular format to the console.
- **[Concurrency](src/main/java/javatest/concurrent)**: Uses producer-consumer tasks with poison pill termination.

---

## Project Structure
- `App` – Entry point, runs both simple and concurrent apps.
- `SimpleAppConfig` – Configuration for the simple app.
- `ConcurrentAppConfig` – Configuration for the concurrent app.
- `SimpleWordFrequencyApp` – Single-threaded word frequency analysis.
- `ConcurrentWordFrequencyApp` – Multi-threaded word frequency analysis.
- `CharacterReader` – Interface for reading characters.
- `WordTokenizer` – Interface for tokenizing words.
- `WordCounter` – Interface for counting words.
- `Reporter` – Interface for reporting results.
- Utility classes: `TokenQueue`, `PoisonPill`, `TokenProducerTask`, `TokenConsumerTask`.

---

## Usage

### Running the Application
Compile and run the `App` class. It will execute both the simple and concurrent word frequency applications sequentially.

```
javac App.java
java App
```

---

## Example Output
Console output will display word frequencies in a tabular format:

```
WORD                 COUNT
It                     2
Of                     2
The                    2
Times                  2
Was                    2
Best                   1
Worst                  1
```

---

## Concurrency Details
The concurrent app:
- Spawns multiple **producer tasks** to tokenize input.
- Uses a **consumer task** to count words.
- Periodically reports snapshots using a **scheduled reporter**.
- Terminates gracefully with a **poison pill**.

---

## Requirements
- Java 17+
- SLF4J for logging  
