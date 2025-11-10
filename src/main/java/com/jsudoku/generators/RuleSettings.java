package com.jsudoku.generators;

import diuf.sudoku.Settings;
import diuf.sudoku.SolvingTechnique;

import java.util.EnumSet;

public class RuleSettings {

    
    public static void settings(){

        Settings.getInstance().setRCNotation(false);

        EnumSet<SolvingTechnique> techs = Settings.getInstance().getTechniques();

        techs.clear();

        techs.add(SolvingTechnique.HiddenSingle);
        techs.add(SolvingTechnique.DirectPointing);
        techs.add(SolvingTechnique.DirectHiddenPair);
        techs.add(SolvingTechnique.NakedSingle);
        techs.add(SolvingTechnique.DirectHiddenTriplet);
        techs.add(SolvingTechnique.PointingClaiming);
        techs.add(SolvingTechnique.NakedPair);
        techs.add(SolvingTechnique.XWing);
        techs.add(SolvingTechnique.HiddenPair);
        techs.add(SolvingTechnique.NakedTriplet);

        techs.add(SolvingTechnique.HiddenTriplet);
        techs.add(SolvingTechnique.XYWing);

        //System.out.println("*********** limited technique set ********");


        techs.add(SolvingTechnique.HiddenQuad);

        techs.add(SolvingTechnique.NakedQuad);
        techs.add(SolvingTechnique.Jellyfish);
        techs.add(SolvingTechnique.XYZWing);
        techs.add(SolvingTechnique.UniqueLoop);
        techs.add(SolvingTechnique.Swordfish);

        techs.add(SolvingTechnique.BivalueUniversalGrave);
        techs.add(SolvingTechnique.AlignedPairExclusion);

        techs.add(SolvingTechnique.ForcingChainCycle);
        techs.add(SolvingTechnique.AlignedTripletExclusion);
        techs.add(SolvingTechnique.NishioForcingChain);
        techs.add(SolvingTechnique.MultipleForcingChain);
        techs.add(SolvingTechnique.DynamicForcingChain);
        /**/

        //System.err.println("set to limited techs.");
        Settings.getInstance().setTechniques(techs);

    }

    public static void settingsEasy(){

        Settings.getInstance().setRCNotation(false);

        EnumSet<SolvingTechnique> techs = Settings.getInstance().getTechniques();
        techs.clear();

        techs.add(SolvingTechnique.HiddenSingle);
        techs.add(SolvingTechnique.DirectPointing);
        techs.add(SolvingTechnique.DirectHiddenPair);
        techs.add(SolvingTechnique.NakedSingle);
        techs.add(SolvingTechnique.DirectHiddenTriplet);
        techs.add(SolvingTechnique.PointingClaiming);
        techs.add(SolvingTechnique.NakedPair);
        techs.add(SolvingTechnique.XWing);
        techs.add(SolvingTechnique.HiddenPair);
        techs.add(SolvingTechnique.NakedTriplet);
        techs.add(SolvingTechnique.HiddenTriplet);
        techs.add(SolvingTechnique.XYWing);

        System.out.println("*********** limited easy technique set ********");

        Settings.getInstance().setTechniques(techs);

    }

    public static void settings(Boolean easy){

        Settings.getInstance().setRCNotation(false);

        EnumSet<SolvingTechnique> techs = Settings.getInstance().getTechniques();

        techs.clear();

        techs.add(SolvingTechnique.HiddenSingle);
        techs.add(SolvingTechnique.DirectPointing);
        techs.add(SolvingTechnique.DirectHiddenPair);
        techs.add(SolvingTechnique.NakedSingle);
        techs.add(SolvingTechnique.DirectHiddenTriplet);
        techs.add(SolvingTechnique.PointingClaiming);
        techs.add(SolvingTechnique.NakedPair);
        techs.add(SolvingTechnique.XWing);
        techs.add(SolvingTechnique.HiddenPair);
        techs.add(SolvingTechnique.NakedTriplet);
        techs.add(SolvingTechnique.Swordfish);
        techs.add(SolvingTechnique.HiddenTriplet);
        techs.add(SolvingTechnique.XYWing);

        //System.out.println("*********** limited technique set ********");

        if(easy) {

            techs.add(SolvingTechnique.HiddenQuad);

            techs.add(SolvingTechnique.NakedQuad);
            techs.add(SolvingTechnique.Jellyfish);
            techs.add(SolvingTechnique.XYZWing);
            techs.add(SolvingTechnique.UniqueLoop);
            techs.add(SolvingTechnique.BivalueUniversalGrave);
            techs.add(SolvingTechnique.AlignedPairExclusion);
            techs.add(SolvingTechnique.ForcingChainCycle);
            techs.add(SolvingTechnique.AlignedTripletExclusion);
            techs.add(SolvingTechnique.NishioForcingChain);
            techs.add(SolvingTechnique.MultipleForcingChain);
            techs.add(SolvingTechnique.DynamicForcingChain);
            /**/
        }
        Settings.getInstance().setTechniques(techs);

        System.out.println("set to ALL techs.");
    }

    public static void settingsAll(){
        EnumSet<SolvingTechnique> techs = Settings.getInstance().getTechniques();

        techs.clear();

        techs.add(SolvingTechnique.HiddenSingle);
        techs.add(SolvingTechnique.DirectPointing);
        techs.add(SolvingTechnique.DirectHiddenPair);
        techs.add(SolvingTechnique.NakedSingle);
        techs.add(SolvingTechnique.DirectHiddenTriplet);
        techs.add(SolvingTechnique.PointingClaiming);
        techs.add(SolvingTechnique.NakedPair);
        techs.add(SolvingTechnique.XWing);
        techs.add(SolvingTechnique.HiddenPair);
        techs.add(SolvingTechnique.NakedTriplet);
        techs.add(SolvingTechnique.Swordfish);
        techs.add(SolvingTechnique.HiddenTriplet);
        techs.add(SolvingTechnique.XYWing);
        techs.add(SolvingTechnique.HiddenQuad);

        techs.add(SolvingTechnique.NakedQuad);
        techs.add(SolvingTechnique.Jellyfish);
        techs.add(SolvingTechnique.XYZWing);
        techs.add(SolvingTechnique.UniqueLoop);
        techs.add(SolvingTechnique.BivalueUniversalGrave);
        techs.add(SolvingTechnique.AlignedPairExclusion);
        techs.add(SolvingTechnique.ForcingChainCycle);
        techs.add(SolvingTechnique.AlignedTripletExclusion);
        techs.add(SolvingTechnique.NishioForcingChain);
        techs.add(SolvingTechnique.MultipleForcingChain);
        techs.add(SolvingTechnique.DynamicForcingChain);

        Settings.getInstance().setTechniques(techs);

        System.err.println("set to ALL techs.");
    }
}
