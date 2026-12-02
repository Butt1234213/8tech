package net.smeh8.eighttech.tier;

import java.util.Map;

import static net.smeh8.eighttech.tier.VoltageTier.*;

public class VoltageTiers {
    public static final Map<VoltageTier, String> VOLTAGE_TIER_INDEX = Map.ofEntries(
            Map.entry(ULV, "ULV"),
            Map.entry(LV, "LV"),
            Map.entry(MV, "MV"),
            Map.entry(HV, "HV"),
            Map.entry(EV, "EV"),
            Map.entry(IV, "IV"),
            Map.entry(LuV, "LuV"),
            Map.entry(ZPM, "ZPM"),
            Map.entry(UV, "UV"),
            Map.entry(UHV, "UHV"),
            Map.entry(UEV, "UEV"),
            Map.entry(UIV, "UIV"),
            Map.entry(UXV, "UXV"),
            Map.entry(OpV, "OPV"),
            Map.entry(MAX, "MAX")
    );
}
