package com.jcover;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class CoverageRecorder {
    private static final Map<String, Set<Integer>> coveredByClass = new ConcurrentHashMap<>();
    private static final Map<String, Set<String>> coveredBranchesByClass = new ConcurrentHashMap<>();

    public static void record(String className, int lineNumber) {
        coveredByClass
                .computeIfAbsent(className, ignored -> ConcurrentHashMap.newKeySet())
                .add(lineNumber);
    }

    public static void recordBranch(String className, String branchKey) {
        coveredBranchesByClass
                .computeIfAbsent(className, ignored -> ConcurrentHashMap.newKeySet())
                .add(branchKey);
    }

    public static Set<Integer> getCoveredLines(String className) {
        return coveredByClass.getOrDefault(className, Collections.emptySet());
    }

    public static Set<String> getCoveredBranches(String className) {
        return coveredBranchesByClass.getOrDefault(className, Collections.emptySet());
    }

    public static void reset() {
        coveredByClass.clear();
        coveredBranchesByClass.clear();
    }
}
