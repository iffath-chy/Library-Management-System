package com.mycompany.projectfinal;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;


@DisplayName("LibraryManagementGUI smoke test")
class LibraryManagementGUISmokeTest {

    private Path dir;

    @BeforeEach
    void setUp() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "needs a display");
        dir = Files.createTempDirectory("library-gui-test");
        FileManager.setDataDirectory(dir.toString());
    }

    @AfterEach
    void tearDown() {
        FileManager.setDataDirectory("");
        if (dir != null) {
            File[] files = dir.toFile().listFiles();
            if (files != null) for (File f : files) f.delete();
            dir.toFile().delete();
        }
    }

    @Test
    @DisplayName("main window has the Dashboard, Books, Members and Borrowings tabs")
    void hasAllTabs() throws Exception {
        final JTabbedPane[] found = new JTabbedPane[1];
        SwingUtilities.invokeAndWait(() -> {
            LibraryManagementGUI gui = new LibraryManagementGUI();
            found[0] = findTabs(gui.getContentPane());
            gui.dispose();
        });

        assertNotNull(found[0]);
        assertEquals(4, found[0].getTabCount());
        assertEquals("Dashboard", found[0].getTitleAt(0));
        assertEquals("Books", found[0].getTitleAt(1));
        assertEquals("Members", found[0].getTitleAt(2));
        assertEquals("Borrowings", found[0].getTitleAt(3));
    }

    private static JTabbedPane findTabs(Container c) {
        for (Component child : c.getComponents()) {
            if (child instanceof JTabbedPane) return (JTabbedPane) child;
            if (child instanceof Container) {
                JTabbedPane t = findTabs((Container) child);
                if (t != null) return t;
            }
        }
        return null;
    }
}
