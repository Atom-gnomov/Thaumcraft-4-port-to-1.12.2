package thaumcraft.common.items;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.lib.CreativeTabThaumcraft;

public class ItemZombieBrain extends ItemFood {

    public ItemZombieBrain() {
        super(4, 0.2F, true);
        this.setPotionEffect(new PotionEffect(MobEffects.HUNGER, 600, 0), 0.8F);
        this.setHasSubtypes(false);
        this.setMaxDamage(0);
        this.setMaxStackSize(64);
        this.setCreativeTab(CreativeTabThaumcraft.tabThaumcraft);
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World world, EntityLivingBase eater) {
        if (!world.isRemote && eater instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) eater;
            if (world.rand.nextFloat() < 0.1F) {
                Thaumcraft.addStickyWarpToPlayer(player, 1);
            } else {
                Thaumcraft.addWarpToPlayer(player, 1 + world.rand.nextInt(3), true);
            }
        }
        return super.onItemUseFinish(stack, world, eater);
    }
}
