package org.example;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Thread)
@Fork(value = 3)
@Warmup(iterations = 3, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
public class JMHExamples {

    private int x = 37;

    private int compute(int d) {
        for (int c = 0; c < 10; c++) {
            d = d * d / 42;
        }
        return d;
    }

    @CompilerControl(CompilerControl.Mode.INLINE)
    public int computeInline(int x) {
        return x * x * x;
    }

    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public int computeNotInline(int x) {
        return x * x * x;
    }

    @Benchmark
    public void sqrtBenchmarkNoBlackhole() {
        for (int i = 0; i < 5000; i++) {
            Math.sqrt(i);
        }
    }

    @Benchmark
    public void sqrtBenchmarkWithBlackhole(Blackhole bh) {
        for (int i = 0; i < 5000; i++) {
            bh.consume(Math.sqrt(i));
        }
    }

    @Benchmark
    public int measureWithoutFoldable() {
        return compute(x); // The source is not predictable.
    }

    @Benchmark
    public int measureWithFoldable() {
        // The source is predictable, and computation is foldable.
        return compute(37);
    }

    @Benchmark
    public int noInlineBenchmark() {
        return computeNotInline(79);
    }

    @Benchmark
    public int inlineBenchmark() {
        return computeInline(79);
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(JMHExamples.class.getSimpleName())
                .jvmArgs("-ea")
                .build();

        new Runner(opt).run();
    }
}