package com.github.akasak02.aoc2024.days;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Day8 extends DaySolution {
    private static class Coord {
        public int row = -1;
        public int col = -1;

        Coord(int row, int col) {
            this.row = row;
            this.col = col;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Coord coord = (Coord) o;
            return row == coord.row && col == coord.col;
        }

        @Override
        public int hashCode() {
            return Objects.hash(row, col);
        }

    }

    private static boolean inAntennaRange(Coord antinode, int maxRow, int maxCol) {
        return antinode.row >= 0 && antinode.col >= 0 && antinode.row < maxRow && antinode.col < maxCol;
    }

    private static boolean inAntennaRange(int row, int col, int maxRow, int maxCol) {
        return row >= 0 && col >= 0 && row < maxRow && col < maxCol;
    }


    private static Set<Coord> groupAntinodeSet(List<Coord> antennas, int maxRow, int maxCol) {
        Set<Coord> antinodes = new HashSet<>();

        for(int aIdx = 1; aIdx < antennas.size(); aIdx++) {

            for(int otherIdx = 0; otherIdx < aIdx; otherIdx++) {
                int deltaRow = antennas.get(aIdx).row - antennas.get(otherIdx).row;
                int deltaCol = antennas.get(aIdx).col - antennas.get(otherIdx).col;

                Coord antinode1 = new Coord(antennas.get(aIdx).row + deltaRow, antennas.get(aIdx).col + deltaCol);
                if(inAntennaRange(antinode1, maxRow, maxCol)) {
                    antinodes.add(antinode1);
                }

                Coord antinode2 = new Coord(antennas.get(otherIdx).row - deltaRow,antennas.get(otherIdx).col - deltaCol);
                if(inAntennaRange(antinode2, maxRow, maxCol)) {
                    antinodes.add(antinode2);
                }

            }

        }


        return antinodes;
    }

    private static Set<Coord> groupAntinodeSetUnlimited(List<Coord> antennas, int maxRow, int maxCol) {
        Set<Coord> antinodes = new HashSet<>();

        for(int aIdx = 1; aIdx < antennas.size(); aIdx++) {

            for(int otherIdx = 0; otherIdx < aIdx; otherIdx++) {
                int deltaRow = antennas.get(aIdx).row - antennas.get(otherIdx).row;
                int deltaCol = antennas.get(aIdx).col - antennas.get(otherIdx).col;

                int potentialRow = antennas.get(aIdx).row;
                int potentialCol = antennas.get(aIdx).col;
                while(inAntennaRange(potentialRow, potentialCol, maxRow, maxCol)) {
                    Coord toInsert = new Coord(potentialRow, potentialCol);
                    antinodes.add(toInsert);
                    potentialRow += deltaRow;
                    potentialCol += deltaCol;
                }

                potentialRow = antennas.get(otherIdx).row;
                potentialCol = antennas.get(otherIdx).col;
                while(inAntennaRange(potentialRow, potentialCol, maxRow, maxCol)) {
                    Coord toInsert = new Coord(potentialRow, potentialCol);
                    antinodes.add(toInsert);
                    potentialRow -= deltaRow;
                    potentialCol -= deltaCol;
                }

            }
        }
        return antinodes;
    }


    private static int countAllAntinodes(Map<Character, List<Coord>> antennaGroups, int maxRow, int maxCol) {
        Set<Coord> antinodeSet = new HashSet<>();
        
        for(List<Coord> antennas : antennaGroups.values()) {
            antinodeSet.addAll(groupAntinodeSet(antennas, maxRow, maxCol));
        }

        return antinodeSet.size();
    }

    private static int countAllAntinodesAdjusted(Map<Character, List<Coord>> antennaGroups, int maxRow, int maxCol) {
        Set<Coord> antinodeSet = new HashSet<>();
        
        for(List<Coord> antennas : antennaGroups.values()) {
            antinodeSet.addAll(groupAntinodeSetUnlimited(antennas, maxRow, maxCol));
        }

        return antinodeSet.size();
    }

    private static Map<Character,List<Coord>> groupByantenna(List<String> plan){
        Map<Character,List<Coord>> antennaGroups = new HashMap<>();

        for(int rowIdx = 0; rowIdx < plan.size(); rowIdx++) {
            for(int colIdx = 0; colIdx < plan.get(0).length(); colIdx++) {

                Character frequency = plan.get(rowIdx).charAt(colIdx);

                if(frequency != '.') {
                    antennaGroups.putIfAbsent(frequency, new ArrayList<>());
                    antennaGroups.get(frequency).add(new Coord(rowIdx, colIdx));
                }
            }
        }

        return antennaGroups;
    }

    public static String solution1(){
        List<String> input = DaySolution.inputList("input8.txt");
        Map<Character, List<Coord>> antennaGroups = groupByantenna(input);
        return String.valueOf(countAllAntinodes(antennaGroups, input.size(), input.get(0).length()));
    }

    public static String solution2(){
        List<String> input = DaySolution.inputList("input8.txt");
        Map<Character, List<Coord>> antennaGroups = groupByantenna(input);
        return String.valueOf(countAllAntinodesAdjusted(antennaGroups, input.size(), input.get(0).length()));
    }
}
