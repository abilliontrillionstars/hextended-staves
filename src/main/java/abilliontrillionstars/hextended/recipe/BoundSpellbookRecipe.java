package abilliontrillionstars.hextended.recipe;

import abilliontrillionstars.hextended.items.bookbinding.ItemBoundSpellbook;
import abilliontrillionstars.hextended.registry.HextendedStavesItems;
import at.petrak.hexcasting.api.utils.NBTHelper;
import at.petrak.hexcasting.common.items.storage.ItemScroll;
import at.petrak.hexcasting.common.lib.HexItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import vazkii.patchouli.common.item.PatchouliItems;

import java.util.List;

public class BoundSpellbookRecipe extends CustomRecipe {

    public static final SimpleCraftingRecipeSerializer<BoundSpellbookRecipe> BOUND_SPELLBOOK_SERIALIZER =
            new SimpleCraftingRecipeSerializer<>(BoundSpellbookRecipe::new);
    public BoundSpellbookRecipe(ResourceLocation id, CraftingBookCategory category) { super(id, category); }

    public static final List<Item> PAGE_ITEMS = List.of(HexItems.FOCUS, HexItems.SCROLL_LARGE, HexItems.SCROLL_MEDIUM, HexItems.SCROLL_SMOL);
    public static final List<Item> EXCLUSIVE_BOOK_PARTS = List.of(PatchouliItems.BOOK, Items.WRITABLE_BOOK, Items.MAP);
    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 9;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        boolean foundCover = false;
        int foundParts = 0;
        boolean foundExclusivePart = false;
        // required parts
        for (int i = 0; i < container.getContainerSize(); i++)
        {
            var stack = container.getItem(i);
            if (stack.is(HextendedStavesItems.SPELLBOOK_COVER))
            {
                // no multiple covers
                if (foundCover) return false;
                foundCover = true;
            }
            else if(PAGE_ITEMS.contains(stack.getItem()))
            {
                // for wierd large crafting tables
                if (foundParts > 8) return false;
                foundParts++;
            }
            else if(EXCLUSIVE_BOOK_PARTS.contains(stack.getItem()))
            {
                // enforce a max of one rclick action part
                if (foundExclusivePart) return false;
                foundExclusivePart = true;
            }
            else if(!stack.isEmpty()) // don't eat non-part items
                return false;
        }
        return foundCover && foundParts > 0;
    }

    @Override
    public @NotNull ItemStack assemble(CraftingContainer inv, RegistryAccess registryAccess) {
        ItemStack result = HextendedStavesItems.BOUND_SPELLBOOK.getDefaultInstance();
        int pageCount = 0;

        for (int i = 0; i < inv.getContainerSize(); i++)
        {
            var stack = inv.getItem(i);

            // can't do switch case with items I guess? oh well
            if (stack.is(HexItems.FOCUS) || (stack.is(HexItems.SCROLL_LARGE) && NBTHelper.hasString(stack, ItemScroll.TAG_OP_ID)) )
                pageCount += 8;
            else if(stack.is(HexItems.SCROLL_LARGE))
                pageCount += 4;
            else if(stack.is(HexItems.SCROLL_MEDIUM))
                pageCount += 2;
            else if(stack.is(HexItems.SCROLL_SMOL))
                pageCount += 1;
            else if(stack.is(PatchouliItems.BOOK))
                NBTHelper.putString(result, ItemBoundSpellbook.TAG_BOOK_USE_ACTION, "hexbook");
            else if(stack.is(Items.WRITABLE_BOOK))
                NBTHelper.putString(result, ItemBoundSpellbook.TAG_BOOK_USE_ACTION, "book_and_quill");
            else if(stack.is(Items.MAP))
                NBTHelper.putString(result, ItemBoundSpellbook.TAG_BOOK_USE_ACTION, "map");

            // default the tag for use action so it's not null
            if (!NBTHelper.hasString(result, ItemBoundSpellbook.TAG_BOOK_USE_ACTION))
                NBTHelper.putString(result, ItemBoundSpellbook.TAG_BOOK_USE_ACTION, "none");
        }
        NBTHelper.putInt(result, ItemBoundSpellbook.TAG_MAX_PAGES, pageCount);
        return result;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return BOUND_SPELLBOOK_SERIALIZER;
    }
}

