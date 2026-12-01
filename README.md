# Lab4

Programvarutestning – Lab 4

## search

A small grep-like Java program that prints the lines of a file containing a pattern.

```
search [options] <pattern> <file>
```

| Option | Meaning |
|--------|---------|
| `-i` | ignore case |
| `-n` | prefix each line with its line number |
| `-v` | invert match (print lines that do **not** match) |
| `-c` | print only the number of matching lines |
| `-w` | match whole words only |

Options can be combined, e.g. `-in`. The pattern is matched as a literal string.
Exit status follows grep: `0` = match found, `1` = no match, `2` = error.

### Build and run

```sh
javac -d out src/Search.java
java -cp out Search cat demo.txt
java -cp out Search -inw cat demo.txt
```

Or use the wrapper script, which compiles on first use:

```sh
./search cat demo.txt
```
