package utility;

public class Functions {
    public static void debug(String message) {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();

        // Print your message
        System.out.println("[DEBUG] " + message);

        // Start from index 2 to skip getStackTrace() and debug() itself
        for (int i = 2; i < stackTrace.length; i++) {
            StackTraceElement frame = stackTrace[i];
            System.out.println("  at " + frame.getClassName() + "." + frame.getMethodName()
                    + " (" + frame.getFileName() + ":" + frame.getLineNumber() + ")");
        }
    }
}