package com.ms.sms.util;

public class GradeUtils {
    public static double gradeToPoint(String grade) {
        if (grade == null) return 0.0;
        switch (grade.trim().toUpperCase()) {
            case "A+":
            case "A":
                return 4.0;
            case "A-":
                return 3.7;
            case "B+":
                return 3.3;
            case "B":
                return 3.0;
            case "B-":
                return 2.7;
            case "C+":
                return 2.3;
            case "C":
                return 2.0;
            case "D":
                return 1.0;
            case "F":
                return 0.0;
            default:
                try { // numeric grade
                    double v = Double.parseDouble(grade);
                    if (v >= 90) return 4.0;
                    if (v >= 80) return 3.0;
                    if (v >= 70) return 2.0;
                    if (v >= 60) return 1.0;
                } catch (Exception e) {
                }
                return 0.0;
        }
    }
}
