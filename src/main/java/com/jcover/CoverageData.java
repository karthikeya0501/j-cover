package com.jcover;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class CoverageData {
    private final String className;
    private final Set<Integer> allLines = new HashSet<>();
    private final Set<Integer> coveredLines = new HashSet<>();
    private final Set<String> allBranches = new HashSet<>();
    private final Set<String> coveredBranches = new HashSet<>();
    private final Map<String, Integer> branchLineByKey = new HashMap<>();
    private int testTotal;
    private int testPassed;
    private int testFailed;
    private final List<String> testFailures = new ArrayList<>();

    public CoverageData(String className) {
        this.className = className;
    }

    public void addLine(int lineNumber) {
        allLines.add(lineNumber);
    }

    public void markCovered(int lineNumber) {
        allLines.add(lineNumber);
        coveredLines.add(lineNumber);
    }

    public void addBranch(String branchKey, int lineNumber) {
        allBranches.add(branchKey);
        branchLineByKey.put(branchKey, lineNumber);
        allLines.add(lineNumber);
    }

    public void markBranchCovered(String branchKey) {
        allBranches.add(branchKey);
        coveredBranches.add(branchKey);
        Integer lineNumber = branchLineByKey.get(branchKey);
        if (lineNumber != null) {
            allLines.add(lineNumber);
        }
    }

    public void setTestResults(int testTotal, int testPassed, int testFailed, List<String> testFailures) {
        this.testTotal = testTotal;
        this.testPassed = testPassed;
        this.testFailed = testFailed;
        this.testFailures.clear();
        if (testFailures != null) {
            this.testFailures.addAll(testFailures);
        }
    }

    public int getTestTotal() {
        return testTotal;
    }

    public int getTestPassed() {
        return testPassed;
    }

    public int getTestFailed() {
        return testFailed;
    }

    public List<String> getTestFailures() {
        return new ArrayList<>(testFailures);
    }

    public String getClassName() {
        return className;
    }

    public int getTotalLines() {
        return allLines.size();
    }

    public int getCoveredLines() {
        return coveredLines.size();
    }

    public int getMissedLines() {
        return getTotalLines() - getCoveredLines();
    }

    public double getCoveragePercentage() {
        if (allLines.isEmpty()) {
            return 0.0;
        }
        return (coveredLines.size() * 100.0) / allLines.size();
    }

    public List<Integer> getCoveredLineNumbers() {
        List<Integer> result = new ArrayList<>(coveredLines);
        Collections.sort(result);
        return result;
    }

    public List<Integer> getMissedLineNumbers() {
        Set<Integer> missed = new TreeSet<>(allLines);
        missed.removeAll(coveredLines);
        return new ArrayList<>(missed);
    }

    public int getTotalBranches() {
        return allBranches.size();
    }

    public int getCoveredBranches() {
        return coveredBranches.size();
    }

    public int getMissedBranches() {
        return getTotalBranches() - getCoveredBranches();
    }

    public double getBranchCoveragePercentage() {
        if (allBranches.isEmpty()) {
            return 100.0;
        }
        return (coveredBranches.size() * 100.0) / allBranches.size();
    }

    public List<String> getCoveredBranchKeys() {
        List<String> result = new ArrayList<>(coveredBranches);
        Collections.sort(result);
        return result;
    }

    public List<String> getMissedBranchKeys() {
        Set<String> missed = new TreeSet<>(allBranches);
        missed.removeAll(coveredBranches);
        return new ArrayList<>(missed);
    }

    public List<Integer> getPartiallyCoveredLineNumbers() {
        Map<Integer, int[]> countsByLine = branchCountsByLine();
        List<Integer> result = new ArrayList<>();
        for (Map.Entry<Integer, int[]> entry : countsByLine.entrySet()) {
            int total = entry.getValue()[0];
            int covered = entry.getValue()[1];
            if (covered > 0 && covered < total) {
                result.add(entry.getKey());
            }
        }
        Collections.sort(result);
        return result;
    }

    public List<Integer> getFullyCoveredBranchLineNumbers() {
        Map<Integer, int[]> countsByLine = branchCountsByLine();
        List<Integer> result = new ArrayList<>();
        for (Map.Entry<Integer, int[]> entry : countsByLine.entrySet()) {
            int total = entry.getValue()[0];
            int covered = entry.getValue()[1];
            if (total > 0 && covered == total) {
                result.add(entry.getKey());
            }
        }
        Collections.sort(result);
        return result;
    }

    public List<Integer> getMissedBranchLineNumbers() {
        Map<Integer, int[]> countsByLine = branchCountsByLine();
        List<Integer> result = new ArrayList<>();
        for (Map.Entry<Integer, int[]> entry : countsByLine.entrySet()) {
            int covered = entry.getValue()[1];
            if (covered == 0) {
                result.add(entry.getKey());
            }
        }
        Collections.sort(result);
        return result;
    }

    private Map<Integer, int[]> branchCountsByLine() {
        Map<Integer, int[]> countsByLine = new HashMap<>();
        for (String branchKey : allBranches) {
            Integer lineNumber = branchLineByKey.get(branchKey);
            if (lineNumber == null) {
                continue;
            }
            int[] counts = countsByLine.computeIfAbsent(lineNumber, ignored -> new int[2]);
            counts[0]++;
            if (coveredBranches.contains(branchKey)) {
                counts[1]++;
            }
        }
        return countsByLine;
    }
}