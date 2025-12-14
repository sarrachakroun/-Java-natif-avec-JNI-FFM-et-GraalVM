package ffm;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.util.Arrays;

public class SigFFM {

    private static final SymbolLookup lookup;
    private static final Linker linker = Linker.nativeLinker();

    static {
        System.loadLibrary("sig"); // Charge libsig.so
        lookup = SymbolLookup.loaderLookup();
    }

    private static final MethodHandle avgHandle;
    private static final MethodHandle varHandle;
    private static final MethodHandle medianHandle;
    private static final MethodHandle convolveHandle;
    private static final MethodHandle movingAvgHandle;
    private static final MethodHandle distanceHandle;
    private static final MethodHandle angleHandle;
    private static final MethodHandle dotProductHandle;
      lookup.find("var").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_INT));

    medianHandle = linker.downcallHandle(
            lookup.find("median").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_INT));

    convolveHandle = linker.downcallHandle(
            lookup.find("convolve").orElseThrow(),
                FunctionDescriptor.ofVoid(ValueLayout.ADDRESS, ValueLayout.JAVA_INT,
    ValueLayout.ADDRESS, ValueLayout.JAVA_INT,
    ValueLayout.ADDRESS));

    movingAvgHandle = linker.downcallHandle(
            lookup.find("moving_avg").orElseThrow(),
                FunctionDescriptor.ofVoid(ValueLayout.ADDRESS, ValueLayout.JAVA_INT,
    ValueLayout.JAVA_INT,
    ValueLayout.ADDRESS));

    static {
        avgHandle = linker.downcallHandle(
                lookup.find("avg").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_INT));

        varHandle = linker.downcallHandle(
          
        distanceHandle = linker.downcallHandle(
                lookup.find("distance").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE,
                        ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE,
                        ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE));

        angleHandle = linker.downcallHandle(
                lookup.find("angle").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE,
                        ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE,
                        ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE));

        dotProductHandle = linker.downcallHandle(
                lookup.find("dot_product").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.ADDRESS,
                        ValueLayout.JAVA_INT));
    }

    public static void main(String[] args) throws Throwable {
        try (Arena arena = Arena.ofConfined()) {
            // --- Stats ---
            double[] data = {1,2,3,4,5,6,7,8,9,10,11,12};
            MemorySegment seg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, data);

            System.out.println("Avg: " + (double) avgHandle.invoke(seg, data.length));
            System.out.println("Var: " + (double) varHandle.invoke(seg, data.length));
            System.out.println("Median: " + (double) medianHandle.invoke(seg, data.length));

            // --- Convolution / Moving Avg ---
            double[] sig = {1,2,3,4,5};
            double[] kern = {0.5,0.5};
            MemorySegment sigSeg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, sig);
            MemorySegment kernSeg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, kern);
            MemorySegment outSeg = arena.allocate(ValueLayout.JAVA_DOUBLE, sig.length);

            convolveHandle.invoke(sigSeg, sig.length, kernSeg, kern.length, outSeg);
            System.out.println("Convolve: " + Arrays.toString(outSeg.toArray(ValueLayout.JAVA_DOUBLE)));

            MemorySegment mAvgOut = arena.allocate(ValueLayout.JAVA_DOUBLE, data.length);
            movingAvgHandle.invoke(seg, data.length, 3, mAvgOut);
            System.out.println("Moving Avg (w=3): " + Arrays.toString(mAvgOut.toArray(ValueLayout.JAVA_DOUBLE)));

            // --- Géométrie / Produit scalaire ---
            System.out.println("Distance: " + (double) distanceHandle.invoke(0.0,0.0,3.0,4.0));

            double[] v1 = {1,2}, v2 = {3,4};
            MemorySegment v1Seg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, v1);
            MemorySegment v2Seg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, v2);
            System.out.println("Dot Product: " + (double) dotProductHandle.invoke(v1Seg,v2Seg,v1.length));
        }
    }
}
