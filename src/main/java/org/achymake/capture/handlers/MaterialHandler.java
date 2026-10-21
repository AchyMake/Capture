package org.achymake.capture.handlers;

import org.achymake.capture.Capture;
import org.achymake.capture.data.Message;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SpawnEggMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;

public class MaterialHandler {
    private Capture getInstance() {
        return Capture.getInstance();
    }
    private FileConfiguration getConfig() {
        return getInstance().getConfig();
    }
    private Message getMessage() {
        return getInstance().getMessage();
    }
    private EntityHandler getEntityHandler() {
        return getInstance().getEntityHandler();
    }
    public Material get(String materialName) {
        return Material.getMaterial(materialName.toUpperCase());
    }
    public ItemStack getItemStack(String materialName, int amount) {
        var material = get(materialName);
        if (material != null) {
            return new ItemStack(material, amount);
        } else return null;
    }
    public boolean isAir(ItemStack itemStack) {
        return itemStack == null || itemStack.getType().equals(get("air"));
    }
    public boolean isPickedUp(ItemStack itemStack) {
        var meta = itemStack.getItemMeta();
        if (meta != null) {
            return meta.getPersistentDataContainer().has(getInstance().getNamespacedKey("carry"));
        } else return false;
    }
    public ItemStack toSpawnEgg(Entity entity) {
        var egg = getItemStack(entity.getType() + "_spawn_egg", 1);
        if (egg != null) {
            var eggMeta = (SpawnEggMeta) egg.getItemMeta();
            if (eggMeta != null) {
                eggMeta.setSpawnedEntity(entity.createSnapshot());
                eggMeta.getPersistentDataContainer().set(getInstance().getNamespacedKey("carry"), PersistentDataType.BOOLEAN, true);
                var name = getEntityHandler().getName(entity);
                var stringList = new ArrayList<String>();
                stringList.add(getMessage().addColor("&9Name&f: " + name));
                var health = getEntityHandler().getHealth(entity);
                if (health != null) {
                    stringList.add(getMessage().addColor("&9Health&f: " + health));
                }
                if (getEntityHandler().isBaby(entity)) {
                    stringList.add(getMessage().addColor("&9Age&f: Baby"));
                } else stringList.add(getMessage().addColor("&9Age&f: Adult"));
                var profession = getEntityHandler().getProfession(entity);
                if (profession != null) {
                    stringList.add(getMessage().addColor("&9Profession&f: " + getMessage().toTitleCase(profession)));
                }
                var jumpStrength = getEntityHandler().getJumpStrength(entity);
                if (jumpStrength != null) {
                    stringList.add(getMessage().addColor("&9Jump Strength&f: " + jumpStrength));
                }
                var color = getEntityHandler().getColor(entity);
                if (color != null) {
                    stringList.add(getMessage().addColor("&9Color&f: " + color));
                }
                var variant = getEntityHandler().getFrogVariant(entity);
                if (variant != null) {
                    stringList.add(getMessage().addColor("&9Variant&f: " + variant));
                }
                eggMeta.setLore(stringList);
                egg.setItemMeta(eggMeta);
                return egg;
            } else return null;
        } else return null;
    }
    public boolean isCaptureItemStack(ItemStack itemStack) {
        if (itemStack != null) {
            return itemStack.getType().equals(get(getConfig().getString("item.type"))) && hasEnchantment(itemStack);
        } else return false;
    }
    public boolean hasEnchantment(ItemStack itemStack) {
        if (itemStack != null) {
            var enchantment = getConfig().getString("item.enchantment");
            if (enchantment.equalsIgnoreCase("none")) {
                return true;
            } else return itemStack.getItemMeta().hasEnchant(Enchantment.getByName(enchantment));
        } else return false;
    }
}