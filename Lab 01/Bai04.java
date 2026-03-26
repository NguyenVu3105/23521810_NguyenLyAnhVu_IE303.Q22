import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Bai04 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Nhập vào số lượng phần tử:");
        int n = sc.nextInt();
        System.out.print("Nhập vào số nguyên dương k:");
        int k = sc.nextInt();
        int[] arr = new int[n];
        System.out.print("Nhập vào " + n + " phần tử:");
        for (int i = 0; i < n; i++) {
            arr[i] = sc.nextInt();
        }

        final int NEG_INF = -1_000_000_000;
        int[][] dp = new int[n + 1][k + 1];
        boolean[][] take = new boolean[n + 1][k + 1];

        for (int i = 0; i <= n; i++) {
            for (int s = 0; s <= k; s++) {
                dp[i][s] = NEG_INF;
            }
        }
        dp[0][0] = 0;

        for (int i = 1; i <= n; i++) {
            int value = arr[i - 1];
            for (int s = 0; s <= k; s++) {
                dp[i][s] = dp[i - 1][s];
                if (s >= value && dp[i - 1][s - value] != NEG_INF) {
                    int candidate = dp[i - 1][s - value] + 1;
                    if (candidate > dp[i][s]) {
                        dp[i][s] = candidate;
                        take[i][s] = true;
                    }
                }
            }
        }

        if (dp[n][k] < 0) {
            System.out.println("Không tồn tại dãy con có tổng bằng " + k);
            sc.close();
            return;
        }

        List<Integer> result = new ArrayList<>();
        int sum = k;
        for (int i = n; i >= 1; i--) {
            if (take[i][sum]) {
                result.add(arr[i - 1]);
                sum -= arr[i - 1];
            }
        }
        Collections.reverse(result);

        for (int i = 0; i < result.size(); i++) {
            if (i > 0) {
                System.out.print(", ");
            }
            System.out.print(result.get(i));
        }
        System.out.println();

        sc.close();
    }
}
