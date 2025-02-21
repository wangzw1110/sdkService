package com.jsudoku.test;

import java.util.BitSet;

public class TestLearningMain {

    public static void main(String[] args){
        BitSet bs = new BitSet(9);

        System.out.println(bs);

        bs.set(9);

        bs.set(100);

        for(int i=11; i<33; i++)
            bs.set(i);

        bs.set(30,false);

        System.out.println(bs);
    }
}
