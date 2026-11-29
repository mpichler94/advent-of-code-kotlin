# aoc-lib architecture

`aoc-lib` is the reusable JVM library behind the Advent of Code solution modules.
It provides a small API for running AoC puzzle solutions handling the common puzzle lifecycle and Advent of Code website access.
The module is published as `at.mpichler.aoc:aoc-lib:1.0.0` (see [`module.yaml`](module.yaml)).

## Components and boundaries

```mermaid
flowchart LR
    Solutions["Year solution modules"] --> Day["Day"]
    Solutions --> PartSolution["PartSolution and Test"]

    subgraph Library["aoc-lib"]
        Day -->|creates one puzzle and runs supplied parts| Puzzle["Puzzle (internal)"]
        Day -->|runs A, then optional B| PartSolution
        PartSolution -->|test, solve, submit| Puzzle
        Puzzle --> FileAccess["FileAccess (internal)"]
        Puzzle --> ApiClient["ApiClient (internal)"]
        ApiClient -->|saves answers found on puzzle page| FileAccess
    end

    ApiClient -->|HTTP and HTML parsing| Website["Advent of Code website"]
    FileAccess -->|token and puzzle cache| LocalFiles[("~/.config/adventofcode")]
```

`Day`, `PartSolution`, and `Test` form the public puzzle-solving API.
`Day` is the entry point used by a solution's `main`; constructing it runs the puzzle immediately.
`Puzzle`, `PuzzleDependencies`, `FileAccess`, `ApiClient`, and the part identifier are internal implementation details.

## Puzzle lifecycle

The following flow is performed for each supplied part, in order: part A, then part B if present.
A failed test skips solving and submitting that part;
it does not prevent `Day` from proceeding to a supplied part B.

```mermaid
flowchart TD
    Start["Construct Day(year, day, partA, optional partB)"] --> Init["Create shared Puzzle and API client"]
    Init --> Part["Run next supplied part"]
    Part --> Example{"Custom example input supplied?"}
    Example -->|Yes| Custom["Use custom example"]
    Example -->|No| CachedExample["Read example cache"]
    CachedExample -->|Cache miss| WebsiteExample["Fetch puzzle page and cache its example"]
    CachedExample -->|Cache hit| Tests["Run example and custom tests"]
    Custom --> Tests
    WebsiteExample --> Tests
    Tests --> Pass{"All tests pass?"}
    Pass -->|No| Next{"Another supplied part?"}
    Pass -->|Yes| Input["Read puzzle input from cache; fetch and cache on miss"]
    Input --> Compute["parseInput → config → compute"]
    Compute --> SubmitGate{"autoSubmit, or user confirms?"}
    SubmitGate -->|No| Next
    SubmitGate -->|Yes| Answer["Check saved answer; refresh puzzle page if missing"]
    Answer --> Known{"Answer already recorded locally?"}
    Known -->|Yes| Existing["Report saved-answer match/mismatch or suppress known-bad value"]
    Existing --> Next
    Known -->|No| Post["Submit answer to Advent of Code"]
    Post --> Save["Cache correct answer or record incorrect answer"]
    Save --> Next
    Next -->|Yes| Part
    Next -->|No| Done["Finish"]
```

### Part contract and testing

A solution subclasses `PartSolution` and implements `parseInput`, `compute`, and `getExampleAnswer`.
It may override `config`, `tests`, and `getExampleInput`.
The example is obtained from the website/cache only when `getExampleInput()` returns `null`;
a supplied custom example avoids that example-page request.
The example and each custom `Test` are evaluated by calling `parseInput`, `config`, and `compute`,
then comparing their string forms with the expected result.
The parser receives input with trailing whitespace removed.

Only after all those tests pass does the part read the real puzzle input and run the same parse/configure/compute sequence.
If `autoSubmit` is `false`, the library asks for confirmation and submits only when the response is exactly `y`; its default is `true`.
A part B implementation is optional.

The custom example only bypasses the website request for the example itself.
The default `Day` construction still creates an API client and reads the session token before running parts,
even if all examples are supplied locally.

### Input, cache, and submission

`Puzzle` checks `FileAccess` before requesting an example or real input.
On a cache miss it uses `ApiClient` to fetch the puzzle page or `/input` endpoint, then saves the result.
The client uses the JDK `HttpClient`, sends the AoC session as a `session` cookie,
and uses Jsoup to parse the HTML page and the response to an answer submission.

By default, the token file is `~/.config/adventofcode/token`;
it should contain the session token without whitespace or a trailing newline.
Puzzle data is stored below `~/.config/adventofcode/<last-10-token-characters>/`,
with a `<year>_<two-digit-day>` prefix.
The suffixes are `_example_input.txt`, `_input.txt`, `a_answer.txt` or `b_answer.txt`,
and `a_bad_answers.txt` or `b_bad_answers.txt`.
Scoping the cache by the token's last ten characters separates data for different sessions;
sessions with the same suffix use the same cache namespace.

Before a submission, `Puzzle` checks the saved answer.
If none is saved, it refreshes the puzzle page; `ApiClient` copies any answers shown there into the local answer cache,
allowing previously completed parts to be recognized.
Answers already recorded as incorrect are not submitted again.
A correct response is cached, while an incorrect response is appended to that part's bad-answer file.
The HTTP client also classifies already-answered, wait, and I/O error responses.
In the current implementation, wait and I/O error results are not persisted and fall through to a generic `Answer submitted` message; that message alone does not confirm a successful submission.

`ApiClient` currently prints its session token during initialization.
Console output or captured logs can therefore contain this credential;
handle them as sensitive data.

## Dependencies and test seams

HTTP requests use the JDK HTTP client.
Tests use the JUnit 5 runner, MockWebServer, and Multik's default backend.
The internal `PuzzleDependencies` and `Day` test constructor allow tests to inject a temporary cache/session and a local server URL.
The tests use `@TempDir` and `MockAocServer`,
so they do not need the real Advent of Code site or the developer's configured token and cache.

See [`PuzzleWorkflowTest.kt`](test/io.github.mpichler94/PuzzleWorkflowTest.kt),
[`ApiClientTest.kt`](test/io.github.mpichler94/ApiClientTest.kt), and
[`FileAccessTest.kt`](test/io.github.mpichler94/FileAccessTest.kt).
