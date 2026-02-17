package edu.univ.erp.util;

import org.mindrot.jbcrypt.BCrypt;

public class GenerateHash {

    public static void main(String[] args) {
        printHash("123");
    }

    private static void printHash(String raw) {
        String hash = BCrypt.hashpw(raw, BCrypt.gensalt());
        System.out.println(raw + " -> " + hash);
        System.out.println();
    }
}
