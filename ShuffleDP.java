import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * quick cli program for the shuffle problem using bottom up dp
 * also tracks table refs exactly like the lab asks
 */
public class ShuffleDP {
    private static long tableReferences = 0;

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

        String x = args[0];
        String y = args[1];
        String z = args[2];

        if (x.length() + y.length() != z.length()) {
            printUsage();
            return;
        }

        boolean[][] table = buildTable(x, y, z);
        boolean isShuffle = table[x.length()][y.length()];

        if (debugLevel == 1) {
            String tableText = formatBooleanTable(table);
            System.out.println(tableText);
            writeTableFile("ShuffleDP-Table", tableText);
        }

        System.out.println(isShuffle ? "yes" : "no");
        System.out.println("Number of table references: " + tableReferences);
    }

    /**
     * builds the dp table for prefixes of x y and z
     */
    private static boolean[][] buildTable(String x, String y, String z) {
        int m = x.length();
        int n = y.length();
        boolean[][] t = new boolean[m + 1][n + 1];
        t[0][0] = true;

        for (int i = 1; i <= m; i++) {
            if (x.charAt(i - 1) == z.charAt(i - 1)) {
                tableReferences++;
                t[i][0] = t[i - 1][0];
            } else {
                t[i][0] = false;
            }
        }

        for (int j = 1; j <= n; j++) {
            if (y.charAt(j - 1) == z.charAt(j - 1)) {
                tableReferences++;
                t[0][j] = t[0][j - 1];
            } else {
                t[0][j] = false;
            }
        }

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                boolean fromX = false;
                if (x.charAt(i - 1) == z.charAt(i + j - 1)) {
                    tableReferences++;
                    fromX = t[i - 1][j];
                }

                boolean fromY = false;
                if (!fromX && y.charAt(j - 1) == z.charAt(i + j - 1)) {
                    tableReferences++;
                    fromY = t[i][j - 1];
                }

                t[i][j] = fromX || fromY;
            }
        }

        return t;
    }

    private static String formatBooleanTable(boolean[][] table) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < table.length; i++) {
            for (int j = 0; j < table[i].length; j++) {
                sb.append(table[i][j] ? 1 : 0);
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
        System.out.println("Usage: java ShuffleDP <X> <Y> <Z> [<debug level>]");
    }
}
