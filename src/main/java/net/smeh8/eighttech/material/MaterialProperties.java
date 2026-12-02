package net.smeh8.eighttech.material;

import net.smeh8.eighttech.tier.VoltageTier;

public class MaterialProperties {
    public VoltageTier tier;
    public MaterialProperties set_tier(VoltageTier value) {
        this.tier = value;
        return this;
    }

    public int color;
    public MaterialProperties set_color(int value) {
        this.color = value;
        return this;
    }
    public enum MaterialSprite {
        Dull,
        Shiny
    }
    public MaterialSprite sprite;
    public MaterialProperties set_sprite(MaterialSprite value) {
        this.sprite = value;
        return this;
    }

    public Boolean hasBlock;
    public MaterialProperties set_hasBlock(Boolean value) {
        this.hasBlock = value;
        return this;
    }
    public Boolean hasCasing;
    public MaterialProperties set_hasCasing(Boolean value) {
        this.hasCasing = value;
        return this;
    }
    public Boolean hasHull;
    public MaterialProperties set_hasHull(Boolean value) {
        this.hasHull = value;
        return this;
    }

    public Boolean hasIngot;
    public MaterialProperties set_hasIngot(Boolean value) {
        this.hasIngot = value;
        return this;
    }
    public Boolean hasDust;
    public MaterialProperties set_hasDust(Boolean value) {
        this.hasDust = value;
        return this;
    }

    public Boolean hasPlate;
    public MaterialProperties set_hasPlate(Boolean value) {
        this.hasPlate = value;
        return this;
    }
    public Boolean hasDensePlate;
    public MaterialProperties set_hasDensePlate(Boolean value) {
        this.hasDensePlate = value;
        return this;
    }
    public Boolean hasSheet;
    public MaterialProperties set_hasSheet(Boolean value) {
        this.hasSheet = value;
        return this;
    }
    public Boolean hasRod;
    public MaterialProperties set_hasRod(Boolean value) {
        this.hasRod = value;
        return this;
    }
    public Boolean hasGear;
    public MaterialProperties set_hasGear(Boolean value) {
        this.hasGear = value;
        return this;
    }
    public Boolean hasSmallGear;
    public MaterialProperties set_hasSmallGear(Boolean value) {
        this.hasSmallGear = value;
        return this;
    }

    public Boolean hasWire;
    public MaterialProperties set_hasWire(Boolean value) {
        this.hasWire = value;
        return this;
    }
    public Boolean hasCoveredWire;
    public MaterialProperties set_hasCoveredWire(Boolean value) {
        this.hasCoveredWire = value;
        return this;
    }

    public Boolean hasCrowbar;
    public MaterialProperties set_hasCrowbar(Boolean value) {
        this.hasCrowbar = value;
        return this;
    }

    public MaterialProperties set_hasNonTool(Boolean value) {
        this.hasBlock = value;
        this.hasCasing = value;
        this.hasHull = value;

        this.hasIngot = value;
        this.hasDust = value;
        this.hasPlate = value;
        this.hasDensePlate = value;
        this.hasSheet = value;
        this.hasRod = value;
        this.hasGear = value;
        this.hasSmallGear = value;

        this.hasWire = value;
        this.hasCoveredWire = value;

        return this;
    }
    public MaterialProperties set_hasTool(Boolean value) {
        this.hasCrowbar = value;

        return this;
    }
    public MaterialProperties set_hasAll(Boolean value) {
        this.hasBlock = value;
        this.hasCasing = value;
        this.hasHull = value;

        this.hasIngot = value;
        this.hasDust = value;
        this.hasPlate = value;
        this.hasDensePlate = value;
        this.hasSheet = value;
        this.hasRod = value;
        this.hasGear = value;
        this.hasSmallGear = value;

        this.hasWire = value;
        this.hasCoveredWire = value;

        this.hasCrowbar = value;

        return this;
    }

    public MaterialProperties() {
        this.tier = VoltageTier.ULV;

        this.color = 0xFFFFFF;
        this.sprite = MaterialSprite.Dull;

        this.hasBlock = true;
        this.hasCasing = false;
        this.hasHull = false;

        this.hasIngot = true;
        this.hasDust = true;
        this.hasPlate = false;
        this.hasDensePlate = false;
        this.hasSheet = false;
        this.hasRod = false;
        this.hasGear = false;
        this.hasSmallGear = false;

        this.hasWire = false;
        this.hasCoveredWire = false;

        this.hasCrowbar = false;
    }

    public Boolean hasNoItemTargets() {
        return (
                !this.hasBlock &&
                !this.hasCasing &&
                !this.hasHull &&
                !this.hasIngot &&
                !this.hasDust &&
                !this.hasPlate &&
                !this.hasDensePlate &&
                !this.hasSheet &&
                !this.hasRod &&
                !this.hasGear &&
                !this.hasSmallGear &&
                !this.hasWire &&
                !this.hasCoveredWire &&
                !this.hasCrowbar
        );
    }
}
