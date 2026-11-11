package com.github.akasak02.aoc2024.days;

import java.util.Arrays;
import java.util.List;
import java.util.function.BinaryOperator;

public class Day7 extends DaySolution {
    private static final BinaryOperator<Long> sumOper = (a, b) -> a + b;
    private static final BinaryOperator<Long> multOper = (a, b) -> a * b;
    private static final BinaryOperator<Long> concatOper = 
        (a, b) -> Long.parseLong(String.valueOf(a) + String.valueOf(b));

    private enum Operation {
        ADD(sumOper),
        MULTIPLY(multOper),
        CONCATENATE(concatOper);

        private BinaryOperator<Long> oper;

        Operation(BinaryOperator<Long> oper) {
            this.oper = oper;
        }

        public BinaryOperator<Long> getOper() {
            return this.oper;
        }
    }

    private static Long operate(long a, long b, BinaryOperator<Long> oper) {
        return oper.apply(a,b);
    }

    private static Long twoOperCalibrate(List<Long> targets, List<List<Long>> partials) {
        long total = 0L;
        long subtotal;

        //boolean[] shouldSum;

        for(int idx = 0; idx < targets.size(); idx++) {

            if(partials.get(idx).size() == 1) {
                total += (partials.get(idx).get(0) == targets.get(idx)) ? targets.get(idx) : 0L;
                continue;
            }

            int shouldSum = 0;
            int iterations = (1 << partials.get(idx).size());
            while(shouldSum < iterations) {
                subtotal = partials.get(idx).get(0);
                for(int bit = 0; bit < (partials.get(idx).size() - 1); bit++) {
                    subtotal = (((1 << bit) & shouldSum) == 0)
                        ? operate(subtotal, partials.get(idx).get(bit + 1), sumOper)
                        : operate(subtotal, partials.get(idx).get(bit + 1), multOper);
                }
                
                if(subtotal == targets.get(idx)) {
                    total += subtotal;
                    break;
                }
                shouldSum++;
            }
        }

        return total;
    }

    private static Long threeOperCalibrate(List<Long> targets, List<List<Long>> partials) {
        long total = 0L;
        //now I must check for each row every permutation of operations.
        //TODO: implement permutation generation method
        return total;
    }


    private interface CalibrationMethod {
        Long apply(List<Long> targets, List<List<Long>> partials);
    }

    private static String calibrate(List<String> inputs, CalibrationMethod calibration) {
        List<Long> targets = inputs.stream()
            .map(s -> Long.parseLong(s.substring(0, s.indexOf(":"))))
            .toList();

        List<List<Long>> partials = inputs.stream()
            .map( s -> Arrays.stream(s.substring(s.indexOf(":") + 1).trim().split("\\s+"))
                .map(Long::parseLong)
                .toList() 
            ).toList();

        return String.valueOf(calibration.apply(targets, partials));
    }

    public static String solution1() {
        List<String> inputData = DaySolution.inputList("input7.txt");

        return calibrate(inputData, Day7::twoOperCalibrate);
    }

    public static String solution2() {
        List<String> inputData = DaySolution.inputList("testinput.txt");

        return DaySolution.solution2();
    }
}
