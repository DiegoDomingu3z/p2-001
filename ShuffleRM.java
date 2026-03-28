import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;

/**
 * quick cli program for the shuffle problem using recursion plus memoization
 * unknown cells stay at value negative one until we actually visit them
 */
public class ShuffleRM {
    private static long tableReferences = 0;
    private static int[][] memo;
    private static String x;
    private static String y;
    private static String z;

    public static void main(String[] args) {
        if (args.length < 3 || args.length > 4) {
            printUsage();
            return;
        }

        int debugLevel = 0;
        if (args.length == 4) {
            try {
                debugLevel = Integer.parseInt(args[3]);
            } catch (NumberFormatException e) {
                printUsage();
                return;
            }
            if (debugLevel != 0 && debugLevel != 1) {
                printUsage();
                return;
            }
        }

        x = args[0];
        y = args[1];
        z = args[2];

        if (x.length() + y.length() != z.length()) {
            printUsage();
            return;
        }

        memo = new int[x.length() + 1][y.length() + 1];
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        boolean isShuffle = solve(x.length(), y.length());

        if (debugLevel == 1) {
            String tableText = formatMemoTable(memo);
            System.out.println(tableText);
            writeTableFile("ShuffleRM-Table", tableText);
        }

        System.out.println(isShuffle ? "yes" : "no");
        System.out.println("Number of table references: " + tableReferences);
    }

    /**
     * top down solve for t i j and memoize each subproblem after first compute
     */
    private static boolean solve(int i, int j) {
        tableReferences++;
        if (memo[i][j] != -1) {
            return memo[i][j] == 1;
        }

        boolean result;
        if (i == 0 && j == 0) {
            result = true;
        } else if (i > 0 && j == 0) {
            result = (x.charAt(i - 1) == z.charAt(i - 1)) && solve(i - 1, 0);
        } else if (i == 0) {
            result = (y.charAt(j - 1) == z.charAt(j - 1)) && solve(0, j - 1);
        } else {
            boolean fromX = (x.charAt(i - 1) == z.charAt(i + j - 1)) && solve(i - 1, j);
            boolean fromY = false;
            if (!fromX) {
                // only try this path when the x path did not already work
                fromY = (y.charAt(j - 1) == z.charAt(i + j - 1)) && solve(i, j - 1);
            }
            result = fromX || fromY;
        }

        memo[i][j] = result ? 1 : 0;
        return result;
    }

    private static String formatMemoTable(int[][] table) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < table.length; i++) {
            for (int j = 0; j < table[i].length; j++) {
                sb.append(String.format("%2d", table[i][j]));
                if (j < table[i].length - 1) {
                    sb.append("  ");
                }
            }
            if (i < table.length - 1) {
                sb.append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    private static void writeTableFile(String fileName, String content) {
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            out.println(content);
        } catch (IOException e) {
            System.err.println("Could not write " + fileName + ": " + e.getMessage());
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java ShuffleRM <X> <Y> <Z> [<debug level>]");
    }
}
