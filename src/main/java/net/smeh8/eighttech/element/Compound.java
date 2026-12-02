package net.smeh8.eighttech.element;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.utils.BlockOrItemVariant;

import java.util.Map;
import java.util.function.Supplier;

public class Compound {
    public Map<ElementOrCompound, Integer> molecules;

    public Compound(Map<ElementOrCompound, Integer> tuples) {
        this.molecules = tuples;
    }

    public static String coefficients(int value) {
        String base = String.valueOf(value);
        StringBuilder payload = new StringBuilder();

        for (char c : base.toCharArray()) {
            payload.append(
                    switch (c) {
                        case '0' -> "₀";
                        case '1' -> "₁";
                        case '2' -> "₂";
                        case '3' -> "₃";
                        case '4' -> "₄";
                        case '5' -> "₅";
                        case '6' -> "₆";
                        case '7' -> "₇";
                        case '8' -> "₈";
                        case '9' -> "₉";
                        default -> "ERROR";
                    }
            );
        }
        return payload.toString();
    }

    public String string() {
        StringBuilder payload = new StringBuilder();

        for (Map.Entry<ElementOrCompound, Integer> entry : this.molecules.entrySet()) {
            StringBuilder temp = new StringBuilder();

            if (entry.getKey() instanceof ElementVal) {
                temp.append(Elements.ELEMENT_INDEX.get(((ElementVal) entry.getKey()).value()));
            } else if (entry.getKey() instanceof CompoundVal) {
                Compound c = ((CompoundVal) entry.getKey()).value();
                temp.append('(');
                temp.append(c.string());
                temp.append(')');
            }

            if (entry.getValue() > 1) temp.append(coefficients(entry.getValue()));

            payload.append(temp);
        }

        return payload.toString();
    }

    public sealed interface ElementOrCompound permits ElementVal, CompoundVal {}
    public record ElementVal(Element value) implements ElementOrCompound {}
    public record CompoundVal(Compound value) implements ElementOrCompound {}
}
