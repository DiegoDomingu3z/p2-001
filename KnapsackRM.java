import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * top down memoized knapsack for this lab
 * keeps value and decision tables in the same recursive pass
 */
public class KnapsackRM {
    private static long tableReferences = 0;
    private static int[] weights;
    private static int[] values;
    private static int[][] vTable;
    private static int[][] dTable;

    public static void main(String[] args) {
        if (args.length < 4 || args.length > 5) {
            printUsage();
            return;
        }

        int debugLevel = 0;
        if (args.length == 5) {
            try {
                debugLevel = Integer.parseInt(args[4]);
            } catch (NumberFormatException e) {
                printUsage();
                return;
            }
            if (debugLevel != 0 && debugLevel != 1) {
                printUsage();
                return;
            }
        }

        int n;
        int capacity;
        try {
            n = Integer.parseInt(args[0]);
            capacity = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            printUsage();
            return;
        }

        if (n <= 0 || capacity < 0) {
            printUsage();
            return;
        }

        try {
            weights = readVector(args[2], n);
            values = readVector(args[3], n);
        } catch (IOException | IllegalArgumentException e) {
            printUsage();
            return;
        }

        vTable = new int[n + 1][capacity + 1];
        dTable = new int[n + 1][capacity + 1];
        for (int[] row : vTable) {
            Arrays.fill(row, -1);
        }
        for (int[] row : dTable) {
            Arrays.fill(row, -1);
        }

        int optimalValue = solve(n, capacity);

        List<Integer> solution = reconstructSolution(n, capacity);
        int totalWeight = sumWeight(solution);

        if (debugLevel == 1) {
            String vText = formatTable(vTable, n, capacity);
            String dText = formatTable(dTable, n, capacity);

            System.out.println("KnapsackRM-VTable:");
            System.out.println(vText);
            System.out.println();
            System.out.println("KnapsackRM-DTable:");
            System.out.println(dText);
            System.out.println();

            writeTableFile("KnapsackRM-VTable", vText);
            writeTableFile("KnapsackRM-DTable", dText);
        }

        System.out.println("Optimal solution:");
        System.out.println(formatSolution(solution));
        System.out.println("Total Weight: " + totalWeight);
        System.out.println("Optimal Value: " + optimalValue);
        System.out.println("Number of table references: " + tableReferences);
    }

    /**
     * returns best value using first i items with given remaining capacity
     */
    private static int solve(int i, int capacity) {
        tableReferences++;
        if (vTable[i][capacity] != -1) {
            return vTable[i][capacity];
        }

        if (i == 0 || capacity == 0) {
            vTable[i][capacity] = 0;
            dTable[i][capacity] = 0;
            return 0;
        }

        if (weights[i] > capacity) {
            // item i does not fit so reuse the best value from the row above
            dTable[i][capacity] = 0;
            vTable[i][capacity] = solve(i - 1, capacity);
            return vTable[i][capacity];
        }

        int withoutItem = solve(i - 1, capacity);
        int withItem = values[i] + solve(i - 1, capacity - weights[i]);
        if (withItem > withoutItem) {
            dTable[i][capacity] = 1;
            vTable[i][capacity] = withItem;
        } else {
            dTable[i][capacity] = 0;
            vTable[i][capacity] = withoutItem;
        }
        return vTable[i][capacity];
    }

    private static int[] readVector(String fileName, int n) throws IOException {
        int[] out = new int[n + 1];
        int index = 1;

        try (BufferedReader in = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = in.readLine()) != null && index <= n) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split("\\s+");
                for (String p : parts) {
                    if (p.isEmpty()) {
                        continue;
                    }
                    out[index++] = Integer.parseInt(p);
                    if (index > n) {
                        break;
                    }
                }
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric value in input file");
        }

        if (index <= n) {
            throw new IllegalArgumentException("Not enough values in input file");
        }
        return out;
    }

    private static List<Integer> reconstructSolution(int n, int capacity) {
        List<Integer> chosen = new ArrayList<>();
        int remaining = capacity;
        for (int i = n; i >= 1 && remaining >= 0; i--) {
            if (dTable[i][remaining] == 1) {
                chosen.add(i);
                remaining -= weights[i];
            }
        }
        Collections.reverse(chosen);
        return chosen;
    }

    private static int sumWeight(List<Integer> solution) {
        int total = 0;
        for (int item : solution) {
            total += weights[item];
        }
        return total;
    }

    private static String formatSolution(List<Integer> solution) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        for (int i = 0; i < solution.size(); i++) {
            sb.append(solution.get(i));
            if (i < solution.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("}");
        return sb.toString();
    }

    private static String formatTable(int[][] table, int n, int capacity) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= n; i++) {
            for (int w = 1; w <= capacity; w++) {
                sb.append(String.format("%-4d", table[i][w]));
            }
            trimTrailingSpaces(sb);
            if (i < n) {
                sb.append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    private static void trimTrailingSpaces(StringBuilder sb) {
        int idx = sb.length() - 1;
        while (idx >= 0 && sb.charAt(idx) == ' ') {
            sb.deleteCharAt(idx);
            idx--;
        }
    }

    private static void writeTableFile(String fileName, String content) {
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            out.println(content);
        } catch (IOException e) {
            System.err.println("Could not write " + fileName + ": " + e.getMessage());
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java KnapsackRM <n> <W> <w.txt> <v.txt> [<debug level>]");
    }
}
