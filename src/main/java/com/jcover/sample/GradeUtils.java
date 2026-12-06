package com.jcover.sample;

public class GradeUtils {

    public String getGrade(int score) {
        if (score >= 90) {
            return "A";
        } else if (score >= 80) {
            return "B";
        } else if (score >= 70) {
            return "C";
        } else {
            return "F";
        }
    }

    public boolean isPassing(int score) {
        return score >= 50;
    }
}
