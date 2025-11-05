import java.util.Random;
import java.util.concurrent.*;
import java.util.Scanner;

public class RPSChallenge {

    // timing config
    private static final int INPUT_TIMEOUT_SECONDS = 5; // fixed 5s window for each round
    private static final int BREAK_BETWEEN_ROUNDS_MS = 2000; // fixed 2s pause between rounds

    // ascii hands (simple, consistent width)
    private static final String[] HANDS = new String[] {
        "rock:\n" +
        "    _______\n" +
        "---'   ____)\n" +
        "      (_____)\n" +
        "      (_____)\n" +
        "      (____)\n" +
        "---.__(___)\n",
        "paper:\n" +
        "    _______\n" +
        "---'   ____)____\n" +
        "          ______)\n" +
        "          _______)\n" +
        "         _______)\n" +
        "---.__________)\n",
        "scissors:\n" +
        "    _______\n" +
        "---'   ____)____\n" +
        "          ______)\n" +
        "       __________)\n" +
        "      (____)\n" +
        "---.__(___)\n"
    };

    private static final String[] GOALS = new String[] { "win", "lose", "draw" };

    public static void main(String[] args) {
        // single scanner instance for the process
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        System.out.println("rock paper scissors challenge");
        System.out.println("the game shows its hand and tells you to win / lose / draw");
        System.out.println("you have 5 seconds to answer each round (1=rock, 2=paper, 3=scissors, 0=quit)");
        System.out.println();

        int round = 1;
        while (true) {
            System.out.println("round " + round + ":");

            // generate round data
            int gameMove = random.nextInt(3); // 0 rock, 1 paper, 2 scissors
            int goal = random.nextInt(3);     // 0 win, 1 lose, 2 draw

            // show prompt
            System.out.println(HANDS[gameMove]);
            System.out.println("your goal: " + GOALS[goal]);
            System.out.print("your choice (1=rock, 2=paper, 3=scissors, 0=quit): ");

            long roundStart = System.currentTimeMillis();
            String input = readLineWithTimeout(scanner, INPUT_TIMEOUT_SECONDS);
            long elapsed = System.currentTimeMillis() - roundStart;

            if (input == null) {
                // no input within the window
                System.out.println();
                System.out.println("too slow: no answer within " + INPUT_TIMEOUT_SECONDS + " seconds");
            } else {
                Integer parsed = tryParseInt(input.trim());
                if (parsed == null) {
                    System.out.println("invalid input");
                    // ensure full round time then pause and ask to continue below
                } else {
                    int val = parsed;
                    if (val == 0) {
                        System.out.println("bye");
                        break;
                    }
                    if (val < 1 || val > 3) {
                        System.out.println("invalid choice");
                    } else {
                        int playerMove = val - 1;
                        boolean ok;
                        if (goal == 0) {          // must win
                            ok = doesWin(playerMove, gameMove);
                        } else if (goal == 1) {   // must lose
                            ok = doesWin(gameMove, playerMove);
                        } else {                  // must draw
                            ok = playerMove == gameMove;
                        }

                        if (ok) {
                            System.out.println("good choice");
                        } else {
                            System.out.println("not correct this time");
                        }
                    }
                }
            }

            // ensure the round consumes the full input window,
            // then always add a fixed break
            finishRoundDelay(elapsed);

            // ask user to explicitly continue or quit
            System.out.print("press enter to go to next round, or type 0 and press enter to quit: ");
            String cont = scanner.nextLine().trim();
            if (cont.equals("0")) {
                System.out.println("bye");
                break;
            }

            // next round
            System.out.println();
            round++;
        }

        scanner.close();
    }

    // informal helper: simple parsing helper
    private static Integer tryParseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return null;
        }
    }

    // rps logic
    private static boolean doesWin(int a, int b) {
        return (a == 0 && b == 2) || (a == 1 && b == 0) || (a == 2 && b == 1);
    }

    // read a single line with timeout using a one-shot executor per round
    private static String readLineWithTimeout(Scanner scanner, int timeoutSeconds) {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        Future<String> fut = ex.submit(scanner::nextLine);
        try {
            return fut.get(timeoutSeconds, TimeUnit.SECONDS);
        } catch (TimeoutException te) {
            fut.cancel(true);
            return null;
        } catch (Exception e) {
            return null;
        } finally {
            ex.shutdownNow();
        }
    }

    // ensure round total 5s, then add a fixed 2s break
    private static void finishRoundDelay(long elapsedMs) {
        long remain = INPUT_TIMEOUT_SECONDS * 1000L - elapsedMs;
        if (remain > 0) {
            sleep(remain);
        }
        sleep(BREAK_BETWEEN_ROUNDS_MS);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }
}
