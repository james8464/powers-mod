import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Bake the 4 by 4 lookup of original metal, textile and gemstone surfaces used by RealmFigure. */
public final class RealmMaterials {
	private static final int[] COLORS = {
			0x040404, 0x101010, 0x242424, 0x404040,
			0x656565, 0xB4B4B4, 0xF9FBFF, 0xFFFFFF,
			0x382014, 0x865026, 0xC78631, 0xF6BF50,
			0xFFF1A9, 0xFFF7DC, 0x153637, 0x99FFFF
	};

	public static void main(String[] args) throws Exception {
		var texture = new BufferedImage(256, 128, BufferedImage.TYPE_INT_ARGB);
		for (int material = 0; material < COLORS.length; material++) {
			int color = COLORS[material];
			for (int y = 0; y < 32; y++) {
				for (int x = 0; x < 64; x++) {
					int grain = Math.floorMod(43 * x + y * 71 + x * y * 9, 13) - 6;
					int fold = Math.floorMod(x - 2 * y + material, 15);
					int delta = grain + (fold == 0 ? 16 : fold < 5 ? 5 : -4);
					if (material <= 1) delta /= 3;
					if (material == 7 || material == 15) delta = 0;
					int pixel = 0xFF000000;
					for (int bit = 0; bit <= 16; bit += 8) {
						pixel |= Math.clamp(((color >>> bit) & 255) + delta, 0, 255) << bit;
					}
					texture.setRGB(material % 4 * 64 + x, material / 4 * 32 + y, pixel);
				}
			}
		}
		ImageIO.write(texture, "png", new File("src/main/resources/assets/powers/textures/entity/realm_metals.png"));
	}
}
