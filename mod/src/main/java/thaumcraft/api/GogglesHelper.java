package thaumcraft.api;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import thaumcraft.api.nodes.IRevealer;

/**
 * Goggles of revealing worn as a helmet or built into one. A helmet that knows
 * about goggles answers through {@link IGoggles} and {@link IRevealer}. Any other
 * helmet counts as soon as its stack carries the {@link #TAG} key, the same key the
 * fortress helm gets from its infusion, so addons need no code in the helmet itself.
 */
public final class GogglesHelper {

    public static final String TAG = "goggles";

    private GogglesHelper() {
    }

    /** Goggles were built into this very stack. */
    public static boolean isBuiltIn(ItemStack helmet) {
        return !helmet.isEmpty() && helmet.hasTagCompound() && helmet.getTagCompound().hasKey(TAG);
    }

    /** Does the wearer see block popups? */
    public static boolean showsPopups(ItemStack helmet, EntityLivingBase wearer) {
        if (helmet.getItem() instanceof IGoggles) {
            return ((IGoggles) helmet.getItem()).showIngamePopups(helmet, wearer);
        }
        return isBuiltIn(helmet);
    }

    /** Does the wearer see aura nodes through walls? */
    public static boolean showsNodes(ItemStack helmet, EntityLivingBase wearer) {
        if (helmet.getItem() instanceof IRevealer) {
            return ((IRevealer) helmet.getItem()).showNodes(helmet, wearer);
        }
        return isBuiltIn(helmet);
    }
}
