package abilliontrillionstars.hextended.items.bookbinding;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.utils.NBTHelper;
import at.petrak.hexcasting.common.blocks.akashic.BlockEntityAkashicBookshelf;
import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vazkii.patchouli.api.PatchouliAPI;
import java.util.List;
import java.util.stream.Stream;

public class ItemBoundSpellbook extends ItemSpellbook
{
    public static String TAG_SELECTED_PAGE = "page_idx";
    // this is a CompoundTag of string numerical keys to SpellData
    // it is 1-indexed, so that 0/0 can be the special case of "it is empty"
    public static String TAG_PAGES = "pages";

    // this stores the names of pages, to be restored when you scroll
    // it is 1-indexed, and the 0-case for TAG_PAGES will be treated as 1
    public static String TAG_PAGE_NAMES = "page_names";

    public static final String TAG_MAX_PAGES = "max_pages";
    public static final int DEFAULT_MAX_PAGES = 32;

    public static final String TAG_BOOK_USE_ACTION = "book_use_action";
    // TODO: have ItemBoundSpellbook extend/implement DyableItem for a colored cover
    public ItemBoundSpellbook(Properties properties) {super(properties);}

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag isAdvanced)
    {
        super.appendHoverText(stack, level, tooltip, isAdvanced);

        String useAction = NBTHelper.getString(stack, ItemBoundSpellbook.TAG_BOOK_USE_ACTION);
        int maxPages = NBTHelper.getInt(stack, ItemBoundSpellbook.TAG_MAX_PAGES);

        tooltip.add(Component.translatable("hextended.tooltip.bound_spellbook.max_pages", Integer.toString(maxPages)).withStyle(ChatFormatting.DARK_GRAY));
        if (useAction != null && !useAction.equals("none"))
            tooltip.add(Component.translatable("hextended.tooltip.bound_spellbook.use_action."+useAction).withStyle(ChatFormatting.GRAY));
    }

    public static int highestPage(ItemStack stack)
    {
        CompoundTag tag = NBTHelper.getCompound(stack, TAG_PAGES);
        if(tag == null)
            return 0;
        return tag.getAllKeys().stream().flatMap(s ->
        {
            try {return Stream.of(Integer.parseInt(s));}
            catch(NumberFormatException e) {return Stream.empty();}
        }).max(Integer::compare).orElse(0);
    }

    public static int rotatePageIdx(ItemStack stack, boolean increase)
    {
        int idx = getPage(stack, 0);
        if(idx != 0)
        {
            idx += increase ? 1 : -1;
            idx = Math.max(1, idx);
        }
        // get from nbt
        int max;
        if(NBTHelper.hasInt(stack, TAG_MAX_PAGES))
            max = NBTHelper.getInt(stack, TAG_MAX_PAGES);
        else
            max = DEFAULT_MAX_PAGES;

        idx = Mth.clamp(idx, 0, max);
        NBTHelper.putInt(stack, TAG_SELECTED_PAGE, idx);

        CompoundTag names = NBTHelper.getCompound(stack, TAG_PAGE_NAMES);
        int shiftedIdx = Math.max(1, idx);
        String nameKey = String.valueOf(shiftedIdx);
        String name = NBTHelper.getString(names, nameKey);
        if(name != null)
            stack.setHoverName(Component.Serializer.fromJson(name));
        else
            stack.resetHoverName();

        return idx;
    }

    public void onCraftedBy(ItemStack itemStack, Level level, Player player)
    {
        level.playSound(player, player.blockPosition(), SoundEvents.UI_LOOM_TAKE_RESULT, SoundSource.PLAYERS, 1f, ((float)Math.random()*0.5f)+0.7f);
    }

    public @NotNull InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        String useAction = NBTHelper.getString(stack, TAG_BOOK_USE_ACTION);
        if(useAction == null)
            return super.use(world, player, hand);

        if(useAction.equals("hexbook"))
            PatchouliAPI.get().openBookGUI(new ResourceLocation("hexcasting", "thehexbook"));

        if(useAction.equals("book_and_quill"))
        {
            // custom gooey opens here, to store the text to
            player.openItemGui(stack, hand);
            // see client callback mixin (because I can't access client things like the custom gooey from here)
        }

        if(useAction.equals("map"))
        {
            // copy the iota from a selected akashic bookshelf onto the selected page
            // see useOn
        }

        return super.use(world, player, hand);
    }

    public @NotNull InteractionResult useOn(UseOnContext ctx) {
        BlockPos posClicked = ctx.getClickedPos();
        ItemStack itemstack = ctx.getItemInHand();

        String useAction = NBTHelper.getString(itemstack, TAG_BOOK_USE_ACTION);
        if (useAction != null && useAction.equals("map"))
        {
            Level level = ctx.getLevel();
            // everyone say hi ben
            BlockEntity ben = level.getBlockEntity(posClicked);
            // new technique learned: pattern variable! here, the second operand to instanceof
            // includes a variable name, beshelf. the successful cast is saved to the variable
            if (ben instanceof BlockEntityAkashicBookshelf beshelf && !level.isClientSide())
            {
                // get the shelf's iota
                CompoundTag tag = beshelf.getIotaTag();
                if (tag == null) return InteractionResult.PASS;
                Iota shelfIota = IotaType.deserialize(tag, (ServerLevel) level);
                // get the spellbook page's iota
                tag = this.readIotaTag(itemstack);
                if (tag == null) return InteractionResult.PASS;
                Iota heldIota = IotaType.deserialize(tag, (ServerLevel) level);
                // the switcheroo
                this.writeDatum(itemstack, shelfIota);
                beshelf.setNewMapping(beshelf.getPattern(), heldIota);

                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
