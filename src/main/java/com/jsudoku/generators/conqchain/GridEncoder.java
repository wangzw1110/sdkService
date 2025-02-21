package com.jsudoku.generators.conqchain;

import diuf.sudoku.Grid;

import java.util.BitSet;

public class GridEncoder {

    // 将 9 位的候选数的 bit 表示解析为有效的候选数字
    public BitSet parseCandidates(short candidateBits) {
        BitSet candidateBitSet = new BitSet(9);
        // 遍历每一位，如果该位为 1，将对应的 bit 设置为 true
        for (int i = 1; i <= 9; i++) {
            if ((candidateBits & (1 << i)) != 0) {  // 检查第 i 位是否为 1
                candidateBitSet.set(i);  // 设置对应的 bit 为 true
            }
        }
        return candidateBitSet;
    }

    // 将候选数字列表转换为 9 位的 bit 表示
    public short encodeCandidates(BitSet candidates) {
        short result = 0;
        for (int i = 0; i < candidates.length(); i++) {
            if (candidates.get(i)) {
                result |= (1 << i);
            }
        }
        return result;
    }
    String padNumber(short num) {
        return String.format("%04d", num);
    }
    public String fullyEncodeGrid(Grid grid){
        StringBuilder result = new StringBuilder();

        for (int y = 0; y < 9; y++) {
            for (int x = 0; x < 9; x++) {
                int value = grid.getCellValue(x, y);
                if (value == 0)
                    result.append('0');
                else
                    result.append(value);
                BitSet pvs = grid.getCell(x, y).getPotentialValues();
                result.append(padNumber(encodeCandidates(pvs)));
            }
        }
        return result.toString();

    }
}
