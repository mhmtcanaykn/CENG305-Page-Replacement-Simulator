CENG 305 - Page Replacement Simulator (PageSim)
Mehmet Can Aykan

Java 8, standard library only.

COMPILE (start in the folder that contains this README)

    cd src
    javac *.java

RUN (still in src)

    java PageSim ../tests/sample.txt
    java PageSim ../tests/sample.txt --sweep 2 4

SOURCE FILES (src/)

    PageSim.java         main class: command line, traces, sweep tables
    InputFile.java       reads and checks the input file
    Reference.java       one read or write of a page
    InputException.java  an error in the command line or the input file
    Algorithm.java       common part: hits, empty frames, M bits, counters
    Fifo.java, Lru.java, Opt.java, Clock.java, Aging.java
                         how each algorithm chooses its victim

TESTS (tests/)

    X.txt is an input file, X.out its traces, X_sweep.out its sweep tables.

     1  sample.txt                 sweep 2 4
     2  t02_lecture.txt            Week 9 lecture string
     3  t03_one_frame.txt          one frame, with writes
     4  t04_more_frames.txt        more frames than different pages
     5  t05_one_page.txt           one page, reads and writes
     6  t06_read_write_evict.txt   read, then write hit, then evicted (FW)
     7  t07_aging_t1.txt           AGING with T = 1
     8  t08_ten_frames.txt         10 frames, two-digit page numbers
     9  t09_many_lines.txt         several lines, blank lines, tabs
    10  t10_long.txt               600 references, sweep 1 20
    11  bad_*.txt, errors.txt      invalid files and command lines

    report_q1.txt, report_q2.txt   strings of report questions 1 and 2, sweep 1 8

    GenerateReferences.java made t10_long.txt (run these in tests/):
        javac GenerateReferences.java
        java GenerateReferences 305 > t10_long.txt

    FindAnomaly.java found the pages of report_q2.txt:
        javac FindAnomaly.java
        java FindAnomaly 305 14 6
