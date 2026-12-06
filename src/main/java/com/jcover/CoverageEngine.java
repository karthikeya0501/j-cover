package com.jcover;

import java.io.InputStream;
import java.util.Set;

/**
 * CoverageEngine
 * The main engine of J-Cover.
 * It ties the other classes together:
 *   1. analyze()  - find all lines and branches with ClassAnalyzer
 *   2. loadInstrumented() - instrument with ASM and load the new class
 *   3. finish()   - collect what CoverageRecorder recorded
 *
 * Main will only call these 3 steps, instead of doing the work itself.
 */
public class CoverageEngine {

    private CoverageData currentData;

    // A small loader that loads ONE class from instrumented bytes,
    // and all other classes normally from the parent loader.
    static class InstrumentedLoader extends ClassLoader {
        private final String targetName;
        private final byte[] targetBytes;

        InstrumentedLoader(String targetName, byte[] targetBytes) {
            super(CoverageEngine.class.getClassLoader());
            this.targetName = targetName;
            this.targetBytes = targetBytes;
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals(targetName)) {
                Class<?> c = findLoadedClass(name);
                if (c == null) {
                    c = defineClass(name, targetBytes, 0, targetBytes.length);
                }
                if (resolve) {
                    resolveClass(c);
                }
                return c;
            }
            return super.loadClass(name, resolve);
        }
    }

    // Step 1: find all lines and branches in the class
    public CoverageData analyze(Class<?> clazz) throws Exception {
        CoverageRecorder.reset();
        ClassAnalyzer analyzer = new ClassAnalyzer();
        currentData = analyzer.analyze(clazz);
        return currentData;
    }

    // Step 2: instrument the class and return a new instance of it
    public Object loadInstrumented(Class<?> clazz) throws Exception {
        String resource = "/" + clazz.getName().replace('.', '/') + ".class";
        byte[] original;
        try (InputStream in = clazz.getResourceAsStream(resource)) {
            original = in.readAllBytes();
        }

        Instrumenter instrumenter = new Instrumenter();
        byte[] instrumented = instrumenter.instrument(original, clazz.getName());

        InstrumentedLoader loader = new InstrumentedLoader(clazz.getName(), instrumented);
        Class<?> instrumentedClass = loader.loadClass(clazz.getName());
        return instrumentedClass.getDeclaredConstructor().newInstance();
    }

    // Step 3: read what the probes recorded and put it into CoverageData
    public CoverageData finish(Class<?> clazz) {
        Set<Integer> covered = CoverageRecorder.getCoveredLines(clazz.getName());
        for (int line : covered) {
            currentData.markCovered(line);
        }

        Set<String> coveredBranches = CoverageRecorder.getCoveredBranches(clazz.getName());
        for (String branchKey : coveredBranches) {
            currentData.markBranchCovered(branchKey);
        }

        return currentData;
    }
}
