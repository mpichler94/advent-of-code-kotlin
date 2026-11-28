# advent-of-code-kotlin

![GitHub](https://img.shields.io/github/license/mpichler94/advent-of-code-kotlin)
![Static Badge](https://img.shields.io/badge/Kotlin-2.4.21-blue)
![womm](https://cdn.rawgit.com/nikku/works-on-my-machine/v0.2.0/badge.svg)
![GitHub last commit (by committer)](https://img.shields.io/github/last-commit/mpichler94/advent-of-code-kotlin)

This repository contains a Kotlin library to help solve the Advent of Code Challenges
(https://adventofcode.com). The library gets puzzle input and example data from the website and can submit results.

There are additional helper functions to work with vectors and do traversals through
graphs. 

See the [aoc-lib architecture guide](aoc-lib/ARCHITECTURE.md) for the library's components and puzzle workflow.

The repository also contains my solutions, with a separate application module for each year from 2021 through 2025.

# Usage

Add the dependency to the `aoc-lib` to your project:

## Maven:
```xml
<dependencies>
    <dependency>
        <groupId>io.github.mpichler94</groupId>
        <artifactId>aoc-lib</artifactId>
        <version>0.0.1</version>
    </dependency>
</dependencies>
```

## Gradle:
```kotlin
dependencies {
    implementation("io.github.mpichler94:aoc-lib:0.0.1")
}
```

## Kotlin Toolchain

```yaml
dependencies:
    - io.github.mpichler94:aoc-lib:0.0.1
```

To solve a puzzle, you need to implement the `PartSolution` for each part of the puzzle.
Then create a `Day` object in the `main` function and run it.
The following snippet shows an example:

```kotlin
class PartA : PartSolution() {
    lateinit var numbers: List<Int>

    override fun parseInput(text: String) {
        numbers = text.trim().split("\n").map { it.toInt() }.toList()
    }

    override fun getExampleAnswer(): String {
        return "7"
    }

    override fun compute(): String {
        return countIncreases().toString()
    }

    private fun countIncreases(): Int {
        return numbers.windowed(2).map { it[1] > it[0] }.count { it }
    }
}

class PartB : PartA() {
    ...
}

fun main() {
    Day(2021, 1, PartA(), PartB())
}
```

# Manual Build and Run

The modules target Java 25. 
Kotlin Toolchain provisions the JDK for builds;
running compiled output requires Java 25 or newer.

## Build

This project uses Kotlin Toolchain `0.14.1`.
The repository wrapper downloads the pinned CLI automatically.

Build all modules from the repository root with:

```shell
./kotlin build
```

Formatting is done with `ktfmt`.

Run all configured checks, including formatting, Detekt, and library coverage, with:
```shell
./kotlin check
```

Run only the formatting check with:
```shell
./kotlin check ktfmtCheck
```

To reformat you can use 
```shell
./kotlin do ktfmtFormat
```


List the library and solution modules with `./kotlin show modules`. Run a solution module with, for example,
`./kotlin run --module year2021`.

Run the test suite with `./kotlin test`. 
Library tests run offline: API calls use OkHttp MockWebServer locally, and cache tests use
temporary directories and test tokens. 
They do not read or modify the configured session token or cache.

Puzzle inputs are different for each user, so the library needs your session 
token to get the puzzle inputs for your specific user. You can get the session 
token from your browser cookies after you are logged in on https://adventofcode.com. 
Check this [post from Stackexchange](https://superuser.com/a/1114501) for help. Then you need to create a 
file with path `~/.config/adventofcode/token` containing the session token without 
whitespace or newlines. On Windows, the path will be 
`C:\User\<username>\.config\adventofcode\token`.
