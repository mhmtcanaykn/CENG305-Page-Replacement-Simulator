# Page Replacement Simulator

A Java 8 command-line simulator that traces and compares five page replacement algorithms: **FIFO, LRU, OPT, CLOCK and AGING**. It uses the standard library only and was written for CENG 305 Operating Systems.

- **Trace mode** shows the frames after every memory reference, with page faults and modified pages.
- **Sweep mode** compares all algorithms over a range of frame counts.
- Counts write-backs of modified pages as well as page faults.
- Checks the input file and the command line, and explains what is wrong.

## Run it

```bash
cd src
javac *.java
java PageSim ../tests/sample.txt               # trace of every algorithm
java PageSim ../tests/sample.txt --sweep 2 4   # tables for 2 to 4 frames
```

## Example

A sweep of the reference string `0w 4 1 2 4w 0 4 1 3w 0 2 1` (`w` marks a write):

```text
Page faults
Frames |  FIFO |   LRU |   OPT | CLOCK | AGING
     2 |    11 |    11 |     9 |    11 |    11
     3 |    11 |    10 |     7 |     8 |     9
     4 |     6 |     6 |     5 |     6 |     7
```

The start of the LRU trace with 3 frames. `*` is a modified page, `F` a page fault and `FW` a fault that also writes a page back:

```text
 Ref | F0  F1  F2  | Fault
  0w |  0*  -   -  | F
   4 |  0*  4   -  | F
   1 |  0*  4   1  | F
   2 |  2   4   1  | FW
  4w |  2   4*  1  | -
```

## Structure

| File in `src/` | What it does |
|---|---|
| `PageSim.java` | Command line, traces and sweep tables |
| `InputFile.java`, `Reference.java` | Read and check the input |
| `InputException.java` | Errors in the input or the command line |
| `Algorithm.java` | Common part: hits, empty frames, modified bits, counters |
| `Fifo.java`, `Lru.java`, `Opt.java`, `Clock.java`, `Aging.java` | How each algorithm chooses its victim |

## Tests and report

In `tests/`, `X.txt` is an input, `X.out` its traces and `X_sweep.out` its sweep tables. The cases cover a single frame, more frames than pages, write-backs, long inputs and invalid files.

`GenerateReferences.java` makes long reference strings. `FindAnomaly.java` searches for strings where FIFO has more faults with more frames (Belady's anomaly).

[`report.pdf`](report.pdf) discusses the results.
