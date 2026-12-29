package su24;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.syncher.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Plane extends Entity {
  private static final EntityDataAccessor<Integer> BOMBS = SynchedEntityData.defineId(Plane.class, EntityDataSerializers.INT);
  public Plane(EntityType<?> t, Level l) { super(t, l); }
  public int bombs() { return entityData.get(BOMBS); }
  public void setBombs(int n) { entityData.set(BOMBS, n); }
  @Override protected void defineSynchedData() { entityData.define(BOMBS, 0); }
  @Override protected void readAdditionalSaveData(CompoundTag t) { setBombs(t.getInt("Bombs")); }
  @Override protected void addAdditionalSaveData(CompoundTag t) { t.putInt("Bombs", bombs()); }
  @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return new ClientboundAddEntityPacket(this); }
  @Override public boolean isPickable() { return !isRemoved(); }
  @Override public double getPassengersRidingOffset() { return 1.2; }
  @Override public LivingEntity getControllingPassenger() {
    return getFirstPassenger() instanceof Player p ? p : null;
  }

  @Override public InteractionResult interact(Player p, InteractionHand hand) {
    ItemStack s = p.getItemInHand(hand);
    if (s.is(Mod.KAB)) {
      if (!level().isClientSide && bombs() < 4) {
        setBombs(bombs() + 1);
        if (!p.getAbilities().instabuild) s.shrink(1);
      }
    } else if (!level().isClientSide) p.startRiding(this);
    return InteractionResult.SUCCESS;
  }

  // удар в креативе убирает самолёт
  @Override public boolean hurt(DamageSource src, float amount) {
    if (!level().isClientSide && src.getEntity() instanceof Player p && p.getAbilities().instabuild) discard();
    return true;
  }

  @Override public void tick() {
    super.tick();
    resetFallDistance();
    if (!isControlledByLocalInstance()) return;
    Vec3 m = getDeltaMovement().add(0, -0.08, 0).multiply(0.9, 0.98, 0.9);
    if (getControllingPassenger() instanceof Player p) {
      setYRot(p.getYRot());
      double speed = p.zza > 0 ? 1.2 : p.zza < 0 ? 0 : 0.5;
      if (speed > 0 && (p.zza > 0 || !onGround())) m = p.getLookAngle().scale(speed);
    }
    setDeltaMovement(m);
    move(MoverType.SELF, m);
  }
}
