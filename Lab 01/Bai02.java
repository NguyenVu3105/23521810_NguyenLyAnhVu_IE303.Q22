public class Bai02 {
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
        double π=tyLeDienTich(10000000, 1)*4;
        System.out.print("Giá trị π xấp xỉ: " + π);
    }
}
