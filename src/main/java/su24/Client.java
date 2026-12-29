package su24;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class Client implements ClientModInitializer {
  @Override public void onInitializeClient() {
    EntityRendererRegistry.register(Mod.PLANE, c -> new EntityRenderer<Plane>(c) {
      @Override public void render(Plane e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(-yaw));
        Block body = Blocks.LIGHT_GRAY_CONCRETE, dark = Blocks.GRAY_CONCRETE;
        box(ps, buf, light, body, -0.4f, 0.5f, -2.2f, 0.8f, 0.6f, 4.4f);  // фюзеляж
        box(ps, buf, light, dark, -0.2f, 0.6f, 2.2f, 0.4f, 0.3f, 0.8f);   // нос
        box(ps, buf, light, body, -2.8f, 0.8f, -0.5f, 5.6f, 0.12f, 1f);   // крылья
        box(ps, buf, light, body, -1.4f, 0.75f, -2.2f, 2.8f, 0.1f, 0.6f); // стабилизаторы
        box(ps, buf, light, body, -0.06f, 1.1f, -2.2f, 0.12f, 1.1f, 0.8f); // киль
        box(ps, buf, light, Blocks.RED_CONCRETE, -0.07f, 1.8f, -2.21f, 0.14f, 0.3f, 0.3f);
        for (float x : new float[]{-0.3f, 0.2f}) box(ps, buf, light, dark, x, 0, 0, 0.1f, 0.5f, 0.2f);
        float[] pos = {-1.2f, 1.0f, -2.0f, 1.8f};
        for (int i = 0; i < e.bombs(); i++) box(ps, buf, light, Blocks.GREEN_CONCRETE, pos[i], 0.55f, -0.5f, 0.2f, 0.2f, 1.1f);
        ps.popPose();
      }
      @Override public ResourceLocation getTextureLocation(Plane e) { return TextureAtlas.LOCATION_BLOCKS; }
    });
    EntityRendererRegistry.register(Mod.BOMB, c -> new EntityRenderer<Bomb>(c) {
      @Override public void render(Bomb e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(-yaw));
        box(ps, buf, light, Blocks.GREEN_CONCRETE, -0.15f, 0, -0.6f, 0.3f, 0.3f, 1.2f);
        ps.popPose();
      }
      @Override public ResourceLocation getTextureLocation(Bomb e) { return TextureAtlas.LOCATION_BLOCKS; }
    });
  }
  static void box(PoseStack ps, MultiBufferSource buf, int light, Block b, float x, float y, float z, float w, float h, float d) {
    ps.pushPose();
    ps.translate(x, y, z);
    ps.scale(w, h, d);
    Minecraft.getInstance().getBlockRenderer().renderSingleBlock(b.defaultBlockState(), ps, buf, light, OverlayTexture.NO_OVERLAY);
    ps.popPose();
  }
}
