package LFSR;

import java.util.Arrays;
import java.util.Scanner;

public class LFSR {
    private int[] state;
    private int[] feedbackPositions;
    private int length;

    public LFSR(int[] initialState, int[] feedbackPositions) {
        this.state = Arrays.copyOf(initialState, initialState.length);
        this.feedbackPositions = Arrays.copyOf(feedbackPositions, feedbackPositions.length);
        this.length = initialState.length;
    }

    public int shift() {
        // Tính feedback bit (XOR của các bit ở vị trí feedback)
        int feedbackBit = 0;
        for (int pos : feedbackPositions) {
            feedbackBit ^= state[pos];
        }

        // Lấy output bit (bit cuối cùng)
        int outputBit = state[length - 1];

        // Dịch toàn bộ state
        System.arraycopy(state, 0, state, 1, length - 1);
        state[0] = feedbackBit;

        return outputBit;
    }

    public int[] generateKeystream(int numBits) {
        int[] keystream = new int[numBits];
        for (int i = 0; i < numBits; i++) {
            keystream[i] = shift();
        }
        return keystream;
    }

    private static String arrayToString(int[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int num : arr) {
            sb.append(num);
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== LFSR EXAMPLE ===");

        System.out.print("Nhập initial state: ");
        String stateInput = scanner.nextLine();
        int[] initialState = new int[stateInput.length()];
        for (int i = 0; i < stateInput.length(); i++) {
            initialState[i] = Character.getNumericValue(stateInput.charAt(i));
        }

        System.out.print("Nhập feedback positions: ");
        String feedbackInput = scanner.nextLine();
        String[] feedbackStrs = feedbackInput.split(" ");
        int[] feedbackPositions = new int[feedbackStrs.length];
        for (int i = 0; i < feedbackStrs.length; i++) {
            feedbackPositions[i] = Integer.parseInt(feedbackStrs[i]);
        }

        System.out.print("Nhập số bit keystream cần tạo: ");
        int numBits = scanner.nextInt();

        LFSR lfsr = new LFSR(initialState, feedbackPositions);

        System.out.println("\nBước | Register | XOR | Output");
        System.out.println("--------------------------------");

        for (int i = 0; i < numBits; i++) {
            int[] oldState = Arrays.copyOf(lfsr.state, lfsr.state.length);
            int output = lfsr.shift();

            int xorResult = 0;
            for (int pos : feedbackPositions) {
                xorResult ^= oldState[pos];
            }

            System.out.printf("%4d | %s | ", i, arrayToString(oldState));
            for (int j = 0; j < feedbackPositions.length; j++) {
                System.out.print(oldState[feedbackPositions[j]]);
                if (j < feedbackPositions.length - 1) {
                    System.out.print(" ⊕ ");
                }
            }
            System.out.printf(" = %d | %6d%n", xorResult, output);
        }

        lfsr = new LFSR(initialState, feedbackPositions);
        int[] keystream = lfsr.generateKeystream(numBits);
        System.out.println("\nKeystream: " + arrayToString(keystream));
    }
}