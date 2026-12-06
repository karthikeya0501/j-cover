package com.jcover;

import org.junit.platform.engine.DiscoverySelector;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.File;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class PasteCodeService {
    private static final Pattern FILE_MARKER = Pattern.compile("^\\s*//\\s*FILE:\\s*([A-Za-z0-9_.$/-]+\\.java)\\s*$");
    private static final Pattern PACKAGE_PATTERN = Pattern.compile("(?m)^\\s*package\\s+([\\w.]+)\\s*;");
    private static final Pattern PUBLIC_TYPE_PATTERN = Pattern.compile("\\bpublic\\s+(?:final\\s+|abstract\\s+)?(?:class|interface|enum|record)\\s+([A-Za-z_$][\\w$]*)");
    private static final Pattern TYPE_PATTERN = Pattern.compile("\\b(?:class|interface|enum|record)\\s+([A-Za-z_$][\\w$]*)");

    public CoverageData analyze(String className, String sourceCode) throws Exception {
        List<SourceFile> sourceFiles = parseSourceFiles(className, sourceCode);
        Path tempDir = Files.createTempDirectory("jcover-paste-project");
        Path sourceRoot = tempDir.resolve("src");
        Path classesRoot = tempDir.resolve("classes");
        Files.createDirectories(sourceRoot);
        Files.createDirectories(classesRoot);

        List<Path> javaFiles = new ArrayList<>();
        for (SourceFile sourceFile : sourceFiles) {
            Path dir = sourceFile.packageName().isBlank()
                    ? sourceRoot
                    : sourceRoot.resolve(sourceFile.packageName().replace('.', '/'));
            Files.createDirectories(dir);
            Path javaFile = dir.resolve(sourceFile.fileName());
            Files.writeString(javaFile, sourceFile.source(), StandardCharsets.UTF_8);
            javaFiles.add(javaFile);
        }

        compile(javaFiles, classesRoot);

        Map<String, byte[]> classBytes = readClassBytes(classesRoot);
        if (classBytes.isEmpty()) {
            throw new IllegalArgumentException("No Java classes were compiled from the pasted code.");
        }

        List<String> testBinaryNames = new ArrayList<>();
        for (SourceFile file : sourceFiles) {
            if (file.isTest() && file.publicClassName() != null) {
                String binary = binaryName(file.packageName(), file.publicClassName());
                if (classBytes.containsKey(binary)) {
                    testBinaryNames.add(binary);
                }
            }
        }
        for (String binaryName : classBytes.keySet()) {
            if (simpleName(binaryName).endsWith("Test") && !testBinaryNames.contains(binaryName)) {
                testBinaryNames.add(binaryName);
            }
        }

        String mainBinaryName = chooseMainBinaryName(className, sourceFiles, classBytes.keySet());
        CoverageData combined = new CoverageData(simpleName(mainBinaryName));
        Map<String, byte[]> instrumentedBytes = new LinkedHashMap<>();
        Instrumenter instrumenter = new Instrumenter();

        for (Map.Entry<String, byte[]> entry : classBytes.entrySet()) {
            String binaryName = entry.getKey();
            if (testBinaryNames.contains(binaryName)) {
                instrumentedBytes.put(binaryName, entry.getValue());
                continue;
            }
            int offset = offsetForClass(binaryName, sourceFiles);
            analyzeLinesAndBranches(entry.getValue(), binaryName, offset, combined);
            instrumentedBytes.put(binaryName, instrumenter.instrument(entry.getValue(), binaryName));
        }

        CoverageRecorder.reset();
        InstrumentedLoader loader = new InstrumentedLoader(PasteCodeService.class.getClassLoader(), instrumentedBytes);
        if (!testBinaryNames.isEmpty()) {
            runJUnitTests(loader, testBinaryNames, combined);
        } else {
            runClass(loader.loadClass(mainBinaryName));
            for (String binaryName : classBytes.keySet()) {
                if (!binaryName.equals(mainBinaryName) && !binaryName.contains("$")) {
                    try {
                        runClass(loader.loadClass(binaryName));
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        for (String binaryName : classBytes.keySet()) {
            if (testBinaryNames.contains(binaryName)) {
                continue;
            }
            int offset = offsetForClass(binaryName, sourceFiles);
            Set<Integer> covered = CoverageRecorder.getCoveredLines(binaryName);
            if (covered != null) {
                for (Integer line : covered) {
                    combined.markCovered(offset + line);
                }
            }
            Set<String> coveredBranches = CoverageRecorder.getCoveredBranches(binaryName);
            if (coveredBranches != null) {
                for (String branchKey : coveredBranches) {
                    combined.markBranchCovered(combinedBranchKey(binaryName, branchKey));
                }
            }
        }

        return combined;
    }

    private void runJUnitTests(InstrumentedLoader loader, List<String> testBinaryNames, CoverageData combined) {
        List<Class<?>> testClasses = new ArrayList<>();
        for (String binaryName : testBinaryNames) {
            try {
                testClasses.add(loader.loadClass(binaryName));
            } catch (Throwable ignored) {
            }
        }
        if (testClasses.isEmpty()) {
            return;
        }
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(testClasses.stream()
                        .map(DiscoverySelectors::selectClass)
                        .toArray(DiscoverySelector[]::new))
                .build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(loader);
        try {
            Launcher launcher = LauncherFactory.create();
            launcher.execute(request, listener);
        } finally {
            Thread.currentThread().setContextClassLoader(previous);
        }
        TestExecutionSummary summary = listener.getSummary();
        List<String> failures = new ArrayList<>();
        for (TestExecutionSummary.Failure failure : summary.getFailures()) {
            String message = failure.getException() == null ? "" : String.valueOf(failure.getException().getMessage());
            failures.add(failure.getTestIdentifier().getDisplayName() + ": " + message);
        }
        combined.setTestResults(
                (int) summary.getTestsFoundCount(),
                (int) summary.getTestsSucceededCount(),
                (int) summary.getTestsFailedCount(),
                failures);
    }

    private List<SourceFile> parseSourceFiles(String className, String sourceCode) {
        String normalized = sourceCode == null ? "" : sourceCode.replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = normalized.split("\n", -1);
        List<SourceFile> files = new ArrayList<>();
        String currentFileName = null;
        int currentOffset = 0;
        List<String> currentLines = new ArrayList<>();
        boolean sawMarker = false;

        for (int i = 0; i < lines.length; i++) {
            Matcher marker = FILE_MARKER.matcher(lines[i]);
            if (marker.matches()) {
                if (sawMarker || !currentLines.isEmpty()) {
                    files.add(makeSourceFile(currentFileName, currentLines, currentOffset, className));
                }
                sawMarker = true;
                currentFileName = Path.of(marker.group(1)).getFileName().toString();
                currentOffset = i + 1;
                currentLines = new ArrayList<>();
            } else {
                currentLines.add(lines[i]);
            }
        }

        if (!currentLines.isEmpty() || files.isEmpty()) {
            files.add(makeSourceFile(currentFileName, currentLines, currentOffset, className));
        }

        return files.stream()
                .filter(file -> !file.source().isBlank())
                .collect(Collectors.toList());
    }

    private SourceFile makeSourceFile(String fileName, List<String> lines, int offset, String className) {
        String source = String.join("\n", lines);
        String publicClass = findFirst(PUBLIC_TYPE_PATTERN, source);
        String resolvedFileName = fileName;
        if (resolvedFileName == null || resolvedFileName.isBlank()) {
            String base = publicClass != null ? publicClass : simpleName(className == null ? "PastedCode" : className);
            resolvedFileName = base + ".java";
        }
        String packageName = findFirst(PACKAGE_PATTERN, source);
        if (packageName == null) {
            packageName = "";
        }
        boolean isTest = resolvedFileName.endsWith("Test.java")
                || source.contains("@Test")
                || source.contains("org.junit.jupiter");
        Set<String> declaredNames = new LinkedHashSet<>();
        Matcher typeMatcher = TYPE_PATTERN.matcher(source);
        while (typeMatcher.find()) {
            declaredNames.add(typeMatcher.group(1));
        }
        return new SourceFile(resolvedFileName, source, offset, packageName, declaredNames, publicClass, isTest);
    }

    private String findFirst(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1) : null;
    }

    private void compile(List<Path> javaFiles, Path classesRoot) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("Java compiler is not available. Run the backend with a JDK.");
        }
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            List<File> files = javaFiles.stream().map(Path::toFile).collect(Collectors.toList());
            Iterable<? extends JavaFileObject> units = fileManager.getJavaFileObjectsFromFiles(files);
            List<String> options = List.of("-proc:none", "-classpath", System.getProperty("java.class.path"), "-d", classesRoot.toString());
            Boolean success = compiler.getTask(null, fileManager, diagnostics, options, null, units).call();
            if (!Boolean.TRUE.equals(success)) {
                String message = diagnostics.getDiagnostics().stream()
                        .map(this::formatDiagnostic)
                        .collect(Collectors.joining("\n"));
                throw new IllegalArgumentException("Pasted code did not compile:\n" + message);
            }
        }
    }

    private String formatDiagnostic(Diagnostic<? extends JavaFileObject> diagnostic) {
        String source = diagnostic.getSource() == null ? "" : diagnostic.getSource().getName() + ":";
        return source + diagnostic.getLineNumber() + " " + diagnostic.getMessage(null);
    }

    private Map<String, byte[]> readClassBytes(Path classesRoot) throws Exception {
        Map<String, byte[]> result = new LinkedHashMap<>();
        try (var stream = Files.walk(classesRoot)) {
            List<Path> classFiles = stream
                    .filter(path -> path.toString().endsWith(".class"))
                    .sorted()
                    .collect(Collectors.toList());
            for (Path classFile : classFiles) {
                String relative = classesRoot.relativize(classFile).toString();
                String binaryName = relative.substring(0, relative.length() - ".class".length())
                        .replace(File.separatorChar, '.')
                        .replace('/', '.');
                result.put(binaryName, Files.readAllBytes(classFile));
            }
        }
        return result;
    }

    private void analyzeLinesAndBranches(byte[] classBytes, String binaryName, int offset, CoverageData combined) {
        ClassReader reader = new ClassReader(classBytes);
        ClassNode classNode = new ClassNode();
        reader.accept(classNode, 0);
        for (MethodNode method : classNode.methods) {
            int currentLine = -1;
            int branchCounter = 0;
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
                if (instruction instanceof LineNumberNode lineNumber) {
                    currentLine = lineNumber.line;
                    combined.addLine(offset + currentLine);
                } else if (instruction instanceof JumpInsnNode jump && ClassAnalyzer.isConditionalJump(jump.getOpcode())) {
                    if (currentLine > 0) {
                        combined.addBranch(combinedBranchKey(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "taken")), offset + currentLine);
                        combined.addBranch(combinedBranchKey(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "fallthrough")), offset + currentLine);
                    }
                    branchCounter++;
                } else if (instruction instanceof TableSwitchInsnNode tableSwitch) {
                    if (currentLine > 0) {
                        for (int i = 0; i < tableSwitch.labels.size(); i++) {
                            combined.addBranch(combinedBranchKey(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "case" + i)), offset + currentLine);
                        }
                        combined.addBranch(combinedBranchKey(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "default")), offset + currentLine);
                    }
                    branchCounter++;
                } else if (instruction instanceof LookupSwitchInsnNode lookupSwitch) {
                    if (currentLine > 0) {
                        for (int i = 0; i < lookupSwitch.labels.size(); i++) {
                            combined.addBranch(combinedBranchKey(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "case" + i)), offset + currentLine);
                        }
                        combined.addBranch(combinedBranchKey(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "default")), offset + currentLine);
                    }
                    branchCounter++;
                }
            }
        }
    }

    private String combinedBranchKey(String binaryName, String branchKey) {
        return binaryName + "#" + branchKey;
    }

    private String chooseMainBinaryName(String className, List<SourceFile> sourceFiles, Set<String> binaryNames) {
        if (className != null && !className.isBlank()) {
            String wanted = className.trim();
            if (binaryNames.contains(wanted)) {
                return wanted;
            }
            for (String binaryName : binaryNames) {
                if (simpleName(binaryName).equals(wanted) || binaryName.endsWith("." + wanted)) {
                    return binaryName;
                }
            }
        }

        for (SourceFile file : sourceFiles) {
            if (!file.isTest() && file.publicClassName() != null && file.source().contains("static void main")) {
                String binary = binaryName(file.packageName(), file.publicClassName());
                if (binaryNames.contains(binary)) {
                    return binary;
                }
            }
        }

        for (SourceFile file : sourceFiles) {
            if (!file.isTest() && file.publicClassName() != null) {
                String binary = binaryName(file.packageName(), file.publicClassName());
                if (binaryNames.contains(binary)) {
                    return binary;
                }
            }
        }

        return binaryNames.iterator().next();
    }

    private String binaryName(String packageName, String simpleName) {
        return packageName == null || packageName.isBlank() ? simpleName : packageName + "." + simpleName;
    }

    private int offsetForClass(String binaryName, List<SourceFile> sourceFiles) {
        String root = simpleName(binaryName);
        int dollar = root.indexOf('$');
        if (dollar >= 0) {
            root = root.substring(0, dollar);
        }
        for (SourceFile file : sourceFiles) {
            if (file.declaredNames().contains(root)) {
                return file.lineOffset();
            }
        }
        for (SourceFile file : sourceFiles) {
            String base = file.fileName().replace(".java", "");
            if (base.equals(root)) {
                return file.lineOffset();
            }
        }
        return sourceFiles.isEmpty() ? 0 : sourceFiles.get(0).lineOffset();
    }

    private String simpleName(String binaryName) {
        int dot = binaryName.lastIndexOf('.');
        return dot >= 0 ? binaryName.substring(dot + 1) : binaryName;
    }

    private void runClass(Class<?> clazz) {
        Object instance = createInstance(clazz);
        invokeMain(clazz);
        for (Method method : clazz.getDeclaredMethods()) {
            int modifiers = method.getModifiers();
            if (method.isSynthetic() || Modifier.isAbstract(modifiers) || Modifier.isNative(modifiers)) {
                continue;
            }
            if (method.getName().equals("main")) {
                continue;
            }
            for (int variant = 0; variant < 4; variant++) {
                try {
                    Object target = Modifier.isStatic(modifiers) ? null : instance;
                    if (target == null && !Modifier.isStatic(modifiers)) {
                        continue;
                    }
                    method.setAccessible(true);
                    method.invoke(target, sampleArguments(method.getParameterTypes(), variant));
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private void invokeMain(Class<?> clazz) {
        try {
            Method main = clazz.getDeclaredMethod("main", String[].class);
            main.setAccessible(true);
            try {
                main.invoke(null, (Object) new String[0]);
            } catch (Throwable ignored) {
            }
            try {
                main.invoke(null, (Object) new String[]{"hello", "5"});
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    private Object createInstance(Class<?> clazz) {
        try {
            Constructor<?> noArg = clazz.getDeclaredConstructor();
            noArg.setAccessible(true);
            return noArg.newInstance();
        } catch (Throwable ignored) {
        }

        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(sampleArguments(constructor.getParameterTypes(), 0));
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private Object[] sampleArguments(Class<?>[] types, int variant) {
        Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            args[i] = sampleValue(types[i], variant);
        }
        return args;
    }

    private Object sampleValue(Class<?> type, int variant) {
        int[] ints = {5, -5, 0, 100};
        long[] longs = {5L, -5L, 0L, 100L};
        double[] doubles = {5.5, -5.5, 0.0, 100.5};
        String[] strings = {"hello", "", "test", "abc"};
        boolean[] booleans = {true, false, true, false};
        char[] chars = {'a', 'b', 'x', 'z'};

        if (type == int.class || type == Integer.class) return ints[variant];
        if (type == long.class || type == Long.class) return longs[variant];
        if (type == double.class || type == Double.class) return doubles[variant];
        if (type == float.class || type == Float.class) return (float) doubles[variant];
        if (type == short.class || type == Short.class) return (short) ints[variant];
        if (type == byte.class || type == Byte.class) return (byte) ints[variant];
        if (type == boolean.class || type == Boolean.class) return booleans[variant];
        if (type == char.class || type == Character.class) return chars[variant];
        if (type == String.class) return strings[variant];
        if (type == BigDecimal.class) return BigDecimal.valueOf(doubles[variant]);
        if (type == LocalDate.class) return LocalDate.now();
        if (type == LocalDateTime.class) return LocalDateTime.now();
        if (type == UUID.class) return UUID.randomUUID();
        if (type == Optional.class) return variant == 1 ? Optional.empty() : Optional.of("hello");
        if (type == Class.class) return String.class;
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length == 0 ? null : constants[variant % constants.length];
        }
        if (type.isArray()) {
            Object array = Array.newInstance(type.getComponentType(), variant == 1 ? 0 : 2);
            for (int i = 0; i < Array.getLength(array); i++) {
                Array.set(array, i, sampleValue(type.getComponentType(), variant));
            }
            return array;
        }
        if (Set.class.isAssignableFrom(type)) return new HashSet<>();
        if (Queue.class.isAssignableFrom(type)) return new ArrayDeque<>();
        if (Collection.class.isAssignableFrom(type)) return new ArrayList<>();
        if (Map.class.isAssignableFrom(type)) return new HashMap<>();
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private record SourceFile(
            String fileName,
            String source,
            int lineOffset,
            String packageName,
            Set<String> declaredNames,
            String publicClassName,
            boolean isTest
    ) {
    }

    private static class InstrumentedLoader extends ClassLoader {
        private final Map<String, byte[]> bytesByName;

        InstrumentedLoader(ClassLoader parent, Map<String, byte[]> bytesByName) {
            super(parent);
            this.bytesByName = bytesByName;
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            synchronized (getClassLoadingLock(name)) {
                Class<?> loaded = findLoadedClass(name);
                if (loaded == null && bytesByName.containsKey(name)) {
                    byte[] bytes = bytesByName.get(name);
                    loaded = defineClass(name, bytes, 0, bytes.length);
                }
                if (loaded == null) {
                    loaded = super.loadClass(name, false);
                }
                if (resolve) {
                    resolveClass(loaded);
                }
                return loaded;
            }
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            byte[] bytes = bytesByName.get(name);
            if (bytes == null) {
                throw new ClassNotFoundException(name);
            }
            return defineClass(name, bytes, 0, bytes.length);
        }
    }
}