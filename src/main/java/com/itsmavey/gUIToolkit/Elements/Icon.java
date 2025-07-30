package com.itsmavey.gUIToolkit.Elements;

import org.bukkit.Material;
import net.kyori.adventure.text.Component;

import java.util.List;
import java.util.Objects;

public class Icon {

    private String Title;
    private Component TitleComponent;
    private List<String> lore;

    private Material Material;
    private int amount;

    public Icon(String title, List<String> lore, Material material, int amount) {
        this.Title = title;
        this.TitleComponent = Component.text(title);

        this.lore = lore;
        this.Material = Objects.requireNonNull(material, "Material cannot be null");
        this.amount = amount;
    }

    public Icon(String title, List<String> lore, Material material) {
        this(title, lore, material, 1);
    }

    public Icon(Icon icon) {
        this.Title = icon.getTitle();
        this.TitleComponent = icon.getTitleComponent();
        this.lore = icon.getLore();
        this.Material = icon.getMaterial();
        this.amount = icon.getAmount();
    }

    public Icon(Component title, List<String> lore, Material material, int amount) {
        this.TitleComponent = title;
        this.Title = title.toString();

        this.lore = lore;
        this.Material = material;
        this.amount = amount;
    }

    public Icon(Component title, List<String> lore, Material material) {
        this(title, lore, material, 1);
    }

    public String getTitle() {
        return this.Title;
    }

    public Component getTitleComponent() {
        return this.TitleComponent;
    }

    public List<String> getLore() {
        return this.lore;
    }

    public Material getMaterial() {
        return this.Material;
    }

    public int getAmount() {
        return this.amount;
    }

    public void setTitle(String title) {
        this.Title = title;
        this.TitleComponent = Component.text(title);
    }

    public void setTitle(Component title) {
        this.TitleComponent = title;
        this.Title = title.toString();
    }

    public void setLore(List<String> lore) {
        this.lore = lore;
    }

    public int setAmount(int amount) {
        this.amount = amount;
        return this.amount;
    }

    public void setMaterial(Material material) {
        this.Material = Objects.requireNonNull(material);
    }

}
