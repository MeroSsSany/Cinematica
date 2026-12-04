package dev.merosssany.cinematica.core.data.rendering;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Objects;

public final class TextureInfo {
    private float width;
    private float height;
    private DynamicTexture texture;
    private final ResourceLocation location;
    
    public TextureInfo(float width, float height, DynamicTexture texture, ResourceLocation location) {
        this.width = width;
        this.height = height;
        this.texture = texture;
        this.location = location;
    }
    
    public TextureInfo(ResourceLocation location, DynamicTexture texture) {
        this(texture.getPixels().getWidth(), texture.getPixels().getHeight(), texture, location);
    }
    
    public static TextureInfo fromResourceLocation(ResourceLocation location) {
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(location);
        int width, height;
        DynamicTexture dTex = null;
        
        if (texture != null) {
            if (texture instanceof DynamicTexture dynamicTexture) {
                NativeImage image = dynamicTexture.getPixels();
                width = image.getWidth();
                height = image.getHeight();
                dTex = dynamicTexture;
                
            } else {
                int textureId = texture.getId();
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
                
                width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
                height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
                
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
            }
            return new TextureInfo(width, height, dTex, location);
        }
        return null;
    }
    
    public static TextureInfo empty() {
        return new TextureInfo(0, 0, null, null);
    }
    
    public boolean isEmpty() {
        return texture == null && location == null;
    }
    
    public float width() {
        return width;
    }
    
    public float height() {
        return height;
    }
    
    public DynamicTexture texture() {
        return texture;
    }
    
    public ResourceLocation location() {
        return location;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (TextureInfo) obj;
        return Float.floatToIntBits(this.width) == Float.floatToIntBits(that.width) &&
                Float.floatToIntBits(this.height) == Float.floatToIntBits(that.height) &&
                Objects.equals(this.texture, that.texture) &&
                Objects.equals(this.location, that.location);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(width, height, texture, location);
    }
    
    @Override
    public String toString() {
        return "TextureInfo[" +
                "width=" + width + ", " +
                "height=" + height + ", " +
                "texture=" + texture + ", " +
                "location=" + location + ']';
    }
    
    public void width(float width) {
        this.width = width;
    }
    
    public void height(float height) {
        this.height = height;
    }
    
    public void texture(DynamicTexture texture) {
        this.texture = texture;
    }
}
