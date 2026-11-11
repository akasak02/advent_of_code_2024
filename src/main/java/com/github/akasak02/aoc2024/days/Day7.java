package com.github.akasak02.aoc2024.days;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BinaryOperator;

public class Day7 extends DaySolution {
    private static final BinaryOperator<Long> sumOper = (a, b) -> a + b;
    private static final BinaryOperator<Long> multOper = (a, b) -> a * b;
    private static final BinaryOperator<Long> concatOper = 
        (a, b) -> {
            String conc = String.valueOf(a).concat(String.valueOf(b));
            try {
                long result = Long.parseLong(conc);
                return result;
            } catch (NumberFormatException e) {
                return Long.MIN_VALUE;
            }
        };


    //all possible operations listed
    private enum Operation {
        ADD,
        MULTIPLY,
        CONCATENATE;
    }

    //class will handle generating all possible permutations with repetitions for operations
    private static class OperationPermutation {        
        private List<Operation> opers;

        OperationPermutation(int size) {
            this.opers = new ArrayList<>(Collections.nCopies(size, Operation.ADD));
        }

        public List<Operation> getPermutation() {
            return new ArrayList<>(this.opers);
        }

        public void nextPermutation() {
            int carry = 1;
            int idx = 0;
            while(idx < this.opers.size() && carry > 0) {
                int newOperOrd = this.opers.get(idx).ordinal() + carry;
                this.opers.set(idx, Operation.values()[newOperOrd % Operation.values().length]);
                carry = newOperOrd / Operation.values().length;
                idx++;
            }
        }

        public int possiblePerms() {
            return (int)Math.pow(Operation.values().length, this.opers.size());
        }
    }

    private static Long operate(long a, long b, BinaryOperator<Long> oper) {
        return oper.apply(a,b);
    }

    private static Long twoOperCalibrate(List<Long> targets, List<List<Long>> partials) {
        long total = 0L;
        long subtotal;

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
        OperationPermutation perm;
        List<Operation> toPerform;
        for(int instanceIdx = 0; instanceIdx < targets.size(); instanceIdx++) {

            perm = new OperationPermutation(partials.get(instanceIdx).size() - 1);
            int possible = perm.possiblePerms();
            
            for(int permIdx = 0; permIdx < possible; permIdx++) {

                toPerform = perm.getPermutation();
                long subtotal = partials.get(instanceIdx).get(0);

                for(int gapIdx = 0; gapIdx < toPerform.size(); gapIdx++) {
                    subtotal = switch (toPerform.get(gapIdx)) {
                        case ADD -> operate(subtotal, partials.get(instanceIdx).get(gapIdx + 1), sumOper);
                        case MULTIPLY -> operate(subtotal, partials.get(instanceIdx).get(gapIdx + 1), multOper);
                        case CONCATENATE -> operate(subtotal, partials.get(instanceIdx).get(gapIdx + 1), concatOper);
                    };

                    if(subtotal == Long.MIN_VALUE) {
                        break;
                    }
                }
                
                if(subtotal == targets.get(instanceIdx)) {
                    total += subtotal;
                    break;
                }

                perm.nextPermutation();

            }
        }
        return total;
    }

    @FunctionalInterface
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
        List<String> inputData = DaySolution.inputList("input7.txt");

        return calibrate(inputData, Day7::threeOperCalibrate);
    }
}
