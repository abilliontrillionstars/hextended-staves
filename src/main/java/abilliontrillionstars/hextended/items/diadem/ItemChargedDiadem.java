package abilliontrillionstars.hextended.items.diadem;

import at.petrak.hexcasting.common.items.HexBaubleItem;
import at.petrak.hexcasting.common.lib.HexAttributes;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import static at.petrak.hexcasting.common.items.ItemLens.SCRY_SIGHT;

public class ItemChargedDiadem extends Item implements HexBaubleItem
{
    public ItemChargedDiadem(Item.Properties properties) { super(properties); }

    @Override
    public Multimap<Attribute, AttributeModifier> getHexBaubleAttrs(ItemStack stack) {
        HashMultimap<Attribute, AttributeModifier> out = HashMultimap.create();
        out.put(HexAttributes.SCRY_SIGHT, SCRY_SIGHT);
        return out;
    }
    // TODO: add the charged diadem's recipe
    // "SCS"
    // "S S"
    // "   "
    // where S is slate, and C is a charged amethyst

    // notes: I thought initially you could make the base one
    // by crafting a helmet of slates, but no
    // to get the base diadem, you should need to shatter the charged

    // also, instead of reimplementing item flaying,
    // consider having a special block crafted with flaying
    // whose purpose is to be broken and collected
    // "Ravenous Amethyst"
    // "The crystal, it's similar to the others I've created this way, but..."
    // "that Butcher's mind, it's changed it. The churning that used to yield"
    // "the growth of clusters has warped into a slinking, angered passion."
    // "It seems to churn outward in, rather than the reverse. I'm not sure"
    // "what it wants--can it want? Is that what I feel from it? Desire?"
    // "Hunger? ... Oh."
    // "Oh, that can't be good..."
}
