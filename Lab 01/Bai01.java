import java.util.Scanner;

public class Bai01 {
    public static double tyLeDienTich(double n, double r) {
        int cnt=0;
        for (int i=0;i<n;i++) {
            double x=((Math.random()*2* r)-r);
            double y=((Math.random()*2* r)-r);
            if (x * x + y * y <= r * r) cnt++;
        }
        return (double) cnt/n;
    }
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Nhập vào bán kính r: ");
        double r = scanner.nextDouble();
        double s= tyLeDienTich(1000000*r,r)*r*r*4;
        System.out.print("Diện tích hình tròn là: " + s);
    }
}
