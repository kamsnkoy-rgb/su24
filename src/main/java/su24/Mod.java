package su24;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class Mod implements ModInitializer {
  public static EntityType<Plane> PLANE;
  public static EntityType<Bomb> BOMB;
  public static Item KAB;

  static <T extends Entity> EntityType<T> entity(String id, EntityType.EntityFactory<T> f, float w, float h) {
    return Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("su24", id),
      FabricEntityTypeBuilder.create(MobCategory.MISC, f).dimensions(EntityDimensions.fixed(w, h))
        .trackRangeChunks(10).trackedUpdateRate(1).build());
  }
  static Item item(String id, Item i) {
    Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("su24", id), i);
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e -> e.accept(i));
    return i;
  }

  @Override public void onInitialize() {
    PLANE = entity("plane", Plane::new, 3f, 1.5f);
    BOMB = entity("bomb", Bomb::new, 0.5f, 0.5f);
    KAB = item("kab", new Item(new Item.Properties().stacksTo(16)));
    item("plane", new Item(new Item.Properties().stacksTo(1)) {
      @Override public InteractionResult useOn(UseOnContext c) {
        if (!c.getLevel().isClientSide) {
          Plane p = new Plane(PLANE, c.getLevel());
          Vec3 v = c.getClickLocation();
          p.setPos(v.x, v.y + 0.2, v.z);
          c.getLevel().addFreshEntity(p);
          c.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
      }
    });
    item("trigger", new Item(new Item.Properties().stacksTo(1)) {
      @Override public InteractionResultHolder<ItemStack> use(Level level, Player pl, InteractionHand hand) {
        if (!level.isClientSide && pl.getVehicle() instanceof Plane p) {
          HitResult hit = pl.pick(250, 0, false);
          if (p.bombs() > 0 && hit.getType() == HitResult.Type.BLOCK) {
            Bomb b = new Bomb(BOMB, level);
            b.setPos(p.getX(), p.getY() - 1, p.getZ());
            b.target = hit.getLocation();
            level.addFreshEntity(b);
            p.setBombs(p.bombs() - 1);
          }
          pl.displayClientMessage(Component.literal("КАБ: " + p.bombs() + "/4"), true);
        }
        return InteractionResultHolder.success(pl.getItemInHand(hand));
      }
    });
  }
}
