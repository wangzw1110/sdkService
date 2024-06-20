package com.jsudoku.generators;

import java.util.BitSet;

public class NothingButTest {

    public static void main(String[] args){

        BitSet b1 = new BitSet(4);
        BitSet b2 = new BitSet(4);

        b1.set(1);
        b1.set(2);
        b2.set(2);
        b2.set(4);


        System.out.println("b1: "+toString(b1));
        System.out.println("b2: "+toString(b2));

        b1.andNot(b2);
        System.out.println("ad: "+toString(b1));

    }

    public static String toString(BitSet b){
        StringBuilder sb = new StringBuilder();
        for(int i=0; i<4; i++){
            if(b.get(i))
                sb.append('1');
            else
                sb.append('0');
        }
        return sb.toString();
    }
}
