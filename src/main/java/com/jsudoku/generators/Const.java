package com.jsudoku.generators;

public class Const {

    public enum level{
        supereaasy(1,1.2),
        easy(0,2),
        medium(2.1,3),
        hard(3,6);

        double minDiff;
        double maxDiff;

        level(double min,double max){
            this.minDiff = min;
            this.maxDiff = max;
        }
        public double getMinDiff() {
            return minDiff;
        }

        public double getMaxDiff() {
            return maxDiff;
        }
    }
}
