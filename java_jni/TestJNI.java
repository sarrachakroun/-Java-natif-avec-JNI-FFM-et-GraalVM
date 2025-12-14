import java.util.Arrays;

public class TestJNI {
    public static void main(String[] args) {
        double[] data = {1, 2, 3, 4, 5};
        double[] kernel = {1, 1};

        System.out.println("hyp(3,4) = " + SigJNI.hyp(3, 4));
        System.out.println("avg(data) = " + SigJNI.avg(data));
        System.out.println("var(data) = " + SigJNI.var(data));

        double[] conv = SigJNI.convolve(data, kernel);
        System.out.println("convolve(data,kernel) = " + Arrays.toString(conv));
    }
}
