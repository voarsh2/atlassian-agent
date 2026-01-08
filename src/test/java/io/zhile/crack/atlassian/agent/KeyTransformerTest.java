package io.zhile.crack.atlassian.agent;

import org.junit.Test;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import static org.junit.Assert.*;

public class KeyTransformerTest {

    @Test
    public void testHandleLicenseDecoder() throws Exception {
        // 1. Setup temporary directory for dummy classes
        Path tempPath = Files.createTempDirectory("agent_test_classes");
        File tempDir = tempPath.toFile();
        tempDir.deleteOnExit();

        try {
            // 2. Create Version2LicenseDecoder dummy class
            File packageDir = new File(tempDir, "com/atlassian/extras/decoder/v2");
            assertTrue(packageDir.mkdirs());

            File sourceFile = new File(packageDir, "Version2LicenseDecoder.java");
            Files.write(sourceFile.toPath(),
                ("package com.atlassian.extras.decoder.v2;\n" +
                 "public class Version2LicenseDecoder {\n" +
                 "    public void verifyLicenseHash() {}\n" +
                 "    public String checkAndGetLicenseText(String s) { return \"\"; }\n" +
                 "}\n").getBytes());

            runJavac(sourceFile);

            // 3. Create LicenseException dummy class
            File commonDir = new File(tempDir, "com/atlassian/extras/common");
            assertTrue(commonDir.mkdirs());

            File leSourceFile = new File(commonDir, "LicenseException.java");
            Files.write(leSourceFile.toPath(),
                ("package com.atlassian.extras.common;\n" +
                 "public class LicenseException extends RuntimeException {\n" +
                 "    public LicenseException(Throwable t) { super(t); }\n" +
                 "}\n").getBytes());

            runJavac(leSourceFile);

            // 4. Create custom ClassLoader
            URL[] urls = new URL[] { tempDir.toURI().toURL() };
            // Use the current test classloader as parent so it can find commons-codec (which is in test dependencies)
            ClassLoader parentLoader = getClass().getClassLoader();
            URLClassLoader appLoader = new URLClassLoader(urls, parentLoader);

            // 5. Instantiate Transformer
            KeyTransformer transformer = new KeyTransformer();
            String className = "com/atlassian/extras/decoder/v2/Version2LicenseDecoder";

            // 6. Transform
            byte[] dummyBytes = new byte[0];
            byte[] result = transformer.transform(appLoader, className, null, null, dummyBytes);

            assertNotNull("Transformation result should not be null", result);
            assertTrue("Transformation result should not be empty", result.length > 0);

        } finally {
            // Cleanup
            Files.walk(tempPath)
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
        }
    }

    @Test
    public void testHandleKeySpec() throws Exception {
        // This test verifies that handleKeySpec returns transformed bytecode.
        // It relies on java.security.spec.EncodedKeySpec being available in the system (it is).
        // And javassist finding it (via ClassPool.getDefault()).

        KeyTransformer transformer = new KeyTransformer();
        String className = "java/security/spec/EncodedKeySpec";

        // We pass empty byte array. The transformer uses ClassPool to read the class.
        byte[] dummyBytes = new byte[0];

        // Note: transform takes "className" with slashes
        byte[] result = transformer.transform(ClassLoader.getSystemClassLoader(), className, null, null, dummyBytes);

        assertNotNull("Transformation result should not be null for EncodedKeySpec", result);
        assertTrue("Transformation result should not be empty for EncodedKeySpec", result.length > 0);
    }

    private void runJavac(File sourceFile) throws Exception {
        Process p = Runtime.getRuntime().exec("javac " + sourceFile.getAbsolutePath());
        p.waitFor();
        if (p.exitValue() != 0) {
            // Read stderr
            java.util.Scanner s = new java.util.Scanner(p.getErrorStream()).useDelimiter("\\A");
            String err = s.hasNext() ? s.next() : "";
            throw new RuntimeException("Failed to compile " + sourceFile.getName() + ": " + err);
        }
    }
}
