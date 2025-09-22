package com.example.payments.utils;

public class TestUtils {
    public static boolean isInTestMode() {
        for (StackTraceElement s : Thread.currentThread().getStackTrace()) {
            if (s.getClassName().toLowerCase().contains("test")) {
                return true;
            }
        }
        return false;
    }   
}
