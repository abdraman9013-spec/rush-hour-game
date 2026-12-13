package hu.unideb.inf.pt.corridorclash.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandShellTest {

    @TempDir
    Path tmp;

    @Test
    void helpAndDefaultAndSqlRoundTrip() {
        CommandShell shell = new CommandShell(tmp.resolve("testdb"));
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buf);
        assertTrue(shell.dispatch("help", out));
        assertTrue(shell.dispatch("default", out));
        assertTrue(shell.dispatch("savedb demo json", out));
        assertTrue(shell.dispatch("listdb", out));
        assertTrue(shell.dispatch("loaddb demo", out));
        assertTrue(shell.dispatch("play", out));
        assertTrue(shell.dispatch("moves", out));
        assertFalse(shell.dispatch("quit", out));
        String text = buf.toString();
        assertTrue(text.contains("DUEL START"));
        assertTrue(text.contains("Legal slides"));
        assertTrue(text.contains("Stored in H2"));
    }
}
