package net.smeh8.eighttech.tier;

import java.util.Map;


public class VoltageTiers {
    public static final Map<Tier, String> VOLTAGE_TIER_INDEX = Map.ofEntries(
            Map.entry(Tier.ULV, "ULV"),
            Map.entry(Tier.LV, "LV"),
            Map.entry(Tier.MV, "MV"),
            Map.entry(Tier.HV, "HV"),
            Map.entry(Tier.EV, "EV"),
            Map.entry(Tier.IV, "IV"),
            Map.entry(Tier.LuV, "LuV"),
            Map.entry(Tier.ZPM, "ZPM"),
            Map.entry(Tier.UV, "UV"),
            Map.entry(Tier.UHV, "UHV"),
            Map.entry(Tier.UEV, "UEV"),
            Map.entry(Tier.UIV, "UIV"),
            Map.entry(Tier.UXV, "UXV"),
            Map.entry(Tier.OpV, "OPV"),
            Map.entry(Tier.MAX, "MAX")
    );
}
