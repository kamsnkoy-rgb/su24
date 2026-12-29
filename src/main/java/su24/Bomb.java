package su24;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;

public class Bomb extends Entity {
  Vec3 target;
  public Bomb(EntityType<?> t, Level l) { super(t, l); }
  @Override protected void defineSynchedData() {}
  @Override protected void readAdditionalSaveData(CompoundTag t) {}
  @Override protected void addAdditionalSaveData(CompoundTag t) {}
  @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return new ClientboundAddEntityPacket(this); }

  @Override public void tick() {
    super.tick();
    if (level().isClientSide) return;
    if (target == null) { discard(); return; }
    Vec3 d = target.subtract(position());
    Vec3 step = d.length() > 1.5 ? d.normalize().scale(1.5) : d;
    Vec3 next = position().add(step);
    HitResult hit = level().clip(new ClipContext(position(), next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
    boolean crash = tickCount > 5 && hit.getType() == HitResult.Type.BLOCK;
    if (d.length() < 1.6 || crash || tickCount > 400) {
      Vec3 at = crash ? hit.getLocation() : position();
      level().explode(this, at.x, at.y, at.z, 6f, true, Level.ExplosionInteraction.TNT);
      discard();
    } else {
      setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
      setPos(next);
    }
  }
}
