# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Java Card coursework (Vietnamese-language course, targeting Java Card Classic 2.2.2). Assignment PDFs are in `documents/lab/` (labs 1–6) and `documents/theory/`. `BaiThucHanh1/` holds five NetBeans/Ant projects, one applet each, plus `APDU_Extended/` (the extended-length example, built only by `run_tests.py`); `BaiThucHanh2/` to `BaiThucHanh6/` are one project per lab, using the package and applet names from the handouts. `LOG.md` lists where the code deliberately differs from the handouts and why; keep such remarks out of code comments. Docs and most comments are in Vietnamese (comments in applet sources usually without diacritics).

## Commands

`run_tests.py` compiles against the real 2.2.2 SDK in `tools/`, converts to CAP (`<lab>/dist/`), loads it into a card simulator and checks the `.scr` scripts. Run from the repository root:

```powershell
python run_tests.py                                          # all labs, about 10 s
python run_tests.py BaiThucHanh4                             # one lab
python run_tests.py -v BaiThucHanh4/scripts/test_diemthi.scr # one script, print every APDU
python run_tests.py --build BaiThucHanh6                     # CAP only
```

Packages, AIDs and applets are declared in each lab's `card.json`. The script syntax (`/install`, `/select`, `/send`, `/reset`, `// Expected ...`) is described at the top of `run_tests.py`. `tools/README.md` says where the SDK, JDK 8 and simulators come from.

The default simulator is Oracle's `cref`, which has real transaction rollback, applet firewall and persistent EEPROM but no RSA above 512 bits, no AES-ECB and no extended APDUs (T=0). What its `Signature.sign()` writes to a persistent array is lost on `/reset`; that is a simulator quirk. Scripts that need those start with `/simulator jcardsim`; jCardSim does not roll back transactions.

The rest of this section is the older lab 1 tooling. Run it from `BaiThucHanh1/` in PowerShell. `ant` is not on PATH; NetBeans 25 bundles one.

```powershell
# Build one project (outputs build/classes and dist/<Project>.jar)
$ant = "C:\Program Files\NetBeans-25\netbeans\extide\ant\bin\ant.bat"
& $ant -f Bai1/build.xml clean dist

# Execute an applet off-card through its DebugRunner main()
& $ant -f Bai1/build.xml run-single "-Drun.class=baithuchanh1.bai1.DebugRunner"

# APDU script suite: all 184 cases, or one applet (-q = summary only)
python scripts/test_runner.py
python scripts/test_runner.py scripts/test_bai3.scr

# Java harness that runs the real applet classes (build Bai3 and Bai4 first)
javac -encoding UTF-8 -cp "lib/api.jar;Bai3/build/classes;Bai4/build/classes" -d build-harness verify_challenger/ChallengerSuite.java
java -cp "lib/api.jar;Bai3/build/classes;Bai4/build/classes;build-harness" verify_challenger.ChallengerSuite
```

There is no linter. The Ant `test` and `run` targets only build and print guidance; they run no tests.

## What the tests actually check

- **`test_runner.py` never runs the Java code.** Its default mode checks `.scr` scripts against `SmartCardOracle`, a Python re-implementation of the five applets. A pass says nothing about a change to an applet. Use the root `run_tests.py` to test the applets; when lab 1 behavior changes, update the oracle and the scripts too.
- `cref` speaks T=0: an INS whose high nibble is 6 or 9 is rejected by the reader, a short Le still returns the full response (6Cxx), and calling `setIncomingAndReceive()` on a command without data gives `6F00`.
- The APDU buffer in `cref` is 133 bytes, so one command carries at most 128 data bytes to applets that read it in one piece.
- `EmpiricalStressHarness` reads the private `Bai4Applet` fields `hoSo` and `doDai` by reflection.
- `--simulator HOST:PORT` is meant for cref/jcwde but writes raw APDU bytes to the socket with no protocol framing, and has not been verified here.
- Java harnesses are standalone `main()` classes, not JUnit: `Bai1/test/`, `Calculator/test/`, `scripts/*.java`, `verify_challenger/`. `CalculatorEmpiricalChallengerTest` must be compiled with `Calculator/test-mock/` ahead of `lib/api.jar`, because it needs `Applet.MOCK_SELECTING_APPLET`.
- `Challenger1CalculatorHarness` has 4 known failures (`LE_1_*`), caused by the API stub's fixed `setOutgoing()` value rather than by the applet.

### Script files

`BaiThucHanh1/scripts/*.scr` is the suite for `test_runner.py`; `all_tests.scr` is a separate file, not an include of the others. The per-project `<Project>/scripts/` files are different scripts, and not all work with the runner:

- `test_runner.py` only understands `/select <AID>` and `/send <hex>` followed by `// Expected Data:` and `// Expected SW:` comments, and its SW must have no space (`6A80`). With `6A 80` it silently assumes `9000`, so the project-level Bai3 and Bai4 scripts show false failures there. The root `run_tests.py` accepts both forms.
- `setup.scr` files are apdutool-style install scripts for cref.

## Architecture

| Project | Applet class | Applet AID |
|---|---|---|
| Calculator | `bai1.MTBT.Calculator` | `11223344550000` |
| Bai1–Bai4 | `baithuchanh1.baiN.BaiNApplet` | `11223344550N01` with N = 1–4, i.e. `11 22 33 44 55 0N 01` |

The package AID is the applet AID without its last byte. Labs 2–4 follow the handouts, where the sixth byte is the lab number, so their AIDs collide with Bai2–Bai4 of lab 1 on a shared card. Lab 1 AIDs are repeated in `BaiThucHanh1/card.json`, `nbproject/project.properties`, each `jcwde.app` (project and suite level), `setup.scr`, and `test_runner.py`; keep them in sync.

Lab 1 applets use CLA `0xA0`; labs 2–6 use CLA `00` without checking it, like the handouts. All share the same shape: `install()` → constructor allocates everything → `process()` returns on `selectingApplet()`, checks CLA, dispatches on INS to handlers that reuse the APDU buffer for the response. In lab 1 only Bai4 is stateful: it stores a comma-separated record plus field offsets and lengths, updated inside a transaction.

### `BaiThucHanh1/lib/api.jar` is a stub, not the real SDK

Only the lab 1 Ant builds, `DebugRunner` and the harnesses use it. It is a small JVM-runnable stand-in for `javacard.framework`, which is what lets `DebugRunner` and the harnesses run applets on a plain JDK. Consequences:

- It has a public `new APDU(byte[])` that the real API does not have. `DebugRunner` depends on it but sits in each project's `src/`, so it gets compiled with the applet.
- Transactions are no-ops, `selectingApplet()` always returns false and `setOutgoing()` always returns 256. Rollback, SELECT and Le handling therefore cannot be tested against it.
- It has no `OwnerPIN`, `javacard.security` or `javacardx.crypto`, which later labs need.
- Ant finds the SDK through `JC_HOME` first, then falls back to this stub. Without a real SDK there is no `converter.jar`, so `dist` succeeds but **produces no CAP file**. javac also accepts code the Converter would reject.

## Java Card coding rules

Source comments cite these by number ("Quy tac 1–6", from `GEMINI.md`):

1. No `new` or array allocation outside `install()`/the constructor.
2. Cast every arithmetic result, index and method argument to `(short)` or `(byte)`; read unsigned bytes with `& 0xFF`. No `int`.
3. Limit EEPROM writes; keep counters, session flags and scratch data in transient arrays.
4. Wrap related persistent updates in one `JCSystem` transaction, abort on error, never nest.
5. Use `ISO7816.OFFSET_*` constants, handle `selectingApplet()`, and follow the APDU receive/send order.
6. Signal errors with `ISOException.throwIt(sw)` and standard status words, never `throw new`.

For more detail see `skills/javacard-dev/SKILL.md` and its `references/`, `HANDBOOK_JAVACARD.md` (long; search it), and `BaiThucHanh1/HUONG_DAN_DEBUG_NETBEANS.md` for simulator setup and NetBeans debugging. `scripts/verify_m4_guide.py` asserts on the exact contents of that debugging guide, so rerun it after editing the guide.
