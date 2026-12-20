package me.pajic.affogatocore.performance;

public class NonBlockingMovement {

    private static int depth;

    private NonBlockingMovement() {}

    public static void enter() {
        depth++;
    }

    public static void exit() {
        depth--;
    }

    public static boolean active() {
        return depth > 0;
    }
}
