import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;

public class ShadowEnchanterImageProc
{
	private static final int SIZE = 128;
	private static final int OUTPUT_SIZE = 32;
	
	private ShadowEnchanterImageProc()
	{
	}
	
	public static void main(String[] args)
			throws IOException
	{
		File runDir = new File("runs", "texproc");
		var srcDir = new File(runDir, "src");
		var dstDir = new File(runDir, "dst");
		srcDir.mkdirs();
		dstDir.mkdirs();
		
		for(var in : srcDir.listFiles())
		{
			if(!in.isFile()) continue;
			BufferedImage input = ImageIO.read(in);
			BufferedImage output = process(input);
			ImageIO.write(output, "PNG", new File(dstDir, in.getName()));
		}
	}
	
	public static BufferedImage process(BufferedImage input)
	{
		if(input.getWidth() != SIZE || input.getHeight() != SIZE)
			throw new IllegalArgumentException("Input must be 128x128");
		
		// Extract the original alpha mask.
		BufferedImage silhouette = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
		
		for(int y = 0; y < SIZE; y++)
			for(int x = 0; x < SIZE; x++)
			{
				int alpha = input.getRGB(x, y) >>> 24;
				silhouette.setRGB(x, y, (alpha << 24) | 0x000000);
			}
		
		// 1. Create black silhouette.
		BufferedImage black = colorize(silhouette, 0x000000);
		
		// 2. Gaussian blur, radius 8.
		BufferedImage blurred8 = gaussianBlur(black, 4);
		
		// 3. Duplicate 7 times and merge.
		BufferedImage outline = duplicateAndMerge(blurred8, 7);
		
		// 4. Create outer-only mask:
		// Remove the original silhouette from the outline.
		BufferedImage outer = subtractAlpha(outline, silhouette);
		
		// Blur the outside portion.
		BufferedImage outerBlur = gaussianBlur(outer, 2);
		
		// Invert the original silhouette mask.
		BufferedImage innerMask = invertMask(silhouette);
		
		// Apply the inverted mask.
		BufferedImage innerBlur = applyMask(outerBlur, innerMask);
		
		// 7. Blur the main outline by 8px.
		outline = gaussianBlur(outline, 8);
		outline = applyMask(outerBlur, silhouette);
		
		// 8. Resize to 32x32.
		outline = resize(outline, OUTPUT_SIZE, OUTPUT_SIZE);
		innerBlur = resize(innerBlur, OUTPUT_SIZE, OUTPUT_SIZE);
		BufferedImage main = resize(input, OUTPUT_SIZE, OUTPUT_SIZE);
		
		// 9. Reduce outline opacity by 50%.
		outline = multiplyAlpha(outline, 0.5F);
		
		// 10. Duplicate main 4 times and merge.
		main = duplicateAndMerge(main, 4);
		
		// 11. Merge everything.
		BufferedImage result = composite(main, innerBlur);
		result = composite(outline, result);
		
		return result;
	}
	
	private static BufferedImage invertMask(BufferedImage mask)
	{
		BufferedImage out = new BufferedImage(
				mask.getWidth(), mask.getHeight(),
				BufferedImage.TYPE_INT_ARGB
		);
		
		for(int y = 0; y < mask.getHeight(); y++)
			for(int x = 0; x < mask.getWidth(); x++)
			{
				int alpha = mask.getRGB(x, y) >>> 24;
				int inverted = 255 - alpha;
				
				out.setRGB(x, y, (inverted << 24) | 0x00FFFFFF);
			}
		
		return out;
	}
	
	/**
	 * Applies a mask's alpha channel to an image's alpha channel.
	 */
	private static BufferedImage applyMask(
			BufferedImage image,
			BufferedImage mask
	)
	{
		BufferedImage out = copy(image);
		
		for(int y = 0; y < image.getHeight(); y++)
			for(int x = 0; x < image.getWidth(); x++)
			{
				int pixel = image.getRGB(x, y);
				int maskAlpha = mask.getRGB(x, y) >>> 24;
				
				int alpha = pixel >>> 24;
				alpha = (alpha * maskAlpha + 127) / 255;
				
				out.setRGB(x, y, (pixel & 0x00FFFFFF) | (alpha << 24));
			}
		
		return out;
	}
	
	private static BufferedImage colorize(BufferedImage image, int rgb)
	{
		BufferedImage out = new BufferedImage(
				image.getWidth(), image.getHeight(),
				BufferedImage.TYPE_INT_ARGB
		);
		
		for(int y = 0; y < image.getHeight(); y++)
			for(int x = 0; x < image.getWidth(); x++)
			{
				int a = image.getRGB(x, y) >>> 24;
				out.setRGB(x, y, (a << 24) | rgb);
			}
		
		return out;
	}
	
	private static BufferedImage multiplyAlpha(BufferedImage image, float factor)
	{
		BufferedImage out = copy(image);
		
		for(int y = 0; y < out.getHeight(); y++)
			for(int x = 0; x < out.getWidth(); x++)
			{
				int argb = out.getRGB(x, y);
				int a = argb >>> 24;
				a = Math.round(a * factor);
				
				out.setRGB(x, y, (argb & 0x00FFFFFF) | (a << 24));
			}
		
		return out;
	}
	
	private static BufferedImage subtractAlpha(BufferedImage image, BufferedImage mask)
	{
		BufferedImage out = new BufferedImage(
				image.getWidth(), image.getHeight(),
				BufferedImage.TYPE_INT_ARGB
		);
		
		for(int y = 0; y < image.getHeight(); y++)
			for(int x = 0; x < image.getWidth(); x++)
			{
				int src = image.getRGB(x, y);
				int maskAlpha = mask.getRGB(x, y) >>> 24;
				int alpha = src >>> 24;
				
				alpha = alpha * (255 - maskAlpha) / 255;
				
				out.setRGB(x, y, (src & 0x00FFFFFF) | (alpha << 24));
			}
		
		return out;
	}
	
	private static BufferedImage duplicateAndMerge(BufferedImage image, int count)
	{
		BufferedImage result = copy(image);
		
		for(int i = 1; i < count; i++)
			result = composite(result, image);
		
		return result;
	}
	
	/**
	 * Standard source-over alpha compositing.
	 */
	private static BufferedImage composite(BufferedImage bottom, BufferedImage top)
	{
		BufferedImage out = new BufferedImage(
				bottom.getWidth(), bottom.getHeight(),
				BufferedImage.TYPE_INT_ARGB
		);
		
		var g = out.createGraphics();
		g.setComposite(AlphaComposite.Src);
		g.drawImage(bottom, 0, 0, null);
		
		g.setComposite(AlphaComposite.SrcOver);
		g.drawImage(top, 0, 0, null);
		g.dispose();
		
		return out;
	}
	
	/**
	 * Separable Gaussian blur with transparent-edge handling.
	 * <p>
	 * Uses premultiplied alpha to prevent color bleeding.
	 */
	private static BufferedImage gaussianBlur(BufferedImage image, float radius)
	{
		int width = image.getWidth();
		int height = image.getHeight();
		
		float[] kernel = createGaussianKernel(radius);
		int r = kernel.length / 2;
		
		float[][][] pixels = new float[4][height][width];
		
		// Convert to premultiplied RGBA.
		for(int y = 0; y < height; y++)
			for(int x = 0; x < width; x++)
			{
				int argb = image.getRGB(x, y);
				
				float a = ((argb >>> 24) & 255) / 255.0F;
				
				pixels[0][y][x] = ((argb >>> 16) & 255) / 255.0F * a;
				pixels[1][y][x] = ((argb >>> 8) & 255) / 255.0F * a;
				pixels[2][y][x] = (argb & 255) / 255.0F * a;
				pixels[3][y][x] = a;
			}
		
		// Horizontal pass.
		float[][][] temp = new float[4][height][width];
		
		for(int c = 0; c < 4; c++)
			for(int y = 0; y < height; y++)
				for(int x = 0; x < width; x++)
				{
					float sum = 0;
					
					for(int k = -r; k <= r; k++)
					{
						int sx = Math.max(0, Math.min(width - 1, x + k));
						sum += pixels[c][y][sx] * kernel[k + r];
					}
					
					temp[c][y][x] = sum;
				}
		
		// Vertical pass.
		BufferedImage out = new BufferedImage(
				width, height, BufferedImage.TYPE_INT_ARGB
		);
		
		for(int y = 0; y < height; y++)
			for(int x = 0; x < width; x++)
			{
				float[] v = new float[4];
				
				for(int c = 0; c < 4; c++)
					for(int k = -r; k <= r; k++)
					{
						int sy = Math.max(0, Math.min(height - 1, y + k));
						v[c] += temp[c][sy][x] * kernel[k + r];
					}
				
				float a = Math.max(0, Math.min(1, v[3]));
				
				int alpha = Math.round(a * 255);
				
				int red = a > 0 ? Math.round(v[0] / a * 255) : 0;
				int green = a > 0 ? Math.round(v[1] / a * 255) : 0;
				int blue = a > 0 ? Math.round(v[2] / a * 255) : 0;
				
				red = Math.max(0, Math.min(255, red));
				green = Math.max(0, Math.min(255, green));
				blue = Math.max(0, Math.min(255, blue));
				
				out.setRGB(x, y,
						(alpha << 24) |
								(red << 16) |
								(green << 8) |
								blue
				);
			}
		
		return out;
	}
	
	private static float[] createGaussianKernel(float sigma)
	{
		int radius = (int) Math.ceil(sigma * 3);
		float[] kernel = new float[radius * 2 + 1];
		
		float sum = 0;
		
		for(int i = -radius; i <= radius; i++)
		{
			float value = (float) Math.exp(
					-(i * i) / (2 * sigma * sigma)
			);
			
			kernel[i + radius] = value;
			sum += value;
		}
		
		for(int i = 0; i < kernel.length; i++)
			kernel[i] /= sum;
		
		return kernel;
	}
	
	private static BufferedImage resize(BufferedImage image, int width, int height)
	{
		BufferedImage out = new BufferedImage(
				width, height, BufferedImage.TYPE_INT_ARGB
		);
		
		Graphics2D g = out.createGraphics();
		
		g.setRenderingHint(
				RenderingHints.KEY_INTERPOLATION,
				RenderingHints.VALUE_INTERPOLATION_BICUBIC
		);
		
		g.setRenderingHint(
				RenderingHints.KEY_RENDERING,
				RenderingHints.VALUE_RENDER_QUALITY
		);
		
		g.setComposite(AlphaComposite.Src);
		g.drawImage(image, 0, 0, width, height, null);
		g.dispose();
		
		return out;
	}
	
	private static BufferedImage copy(BufferedImage image)
	{
		BufferedImage out = new BufferedImage(
				image.getWidth(), image.getHeight(),
				BufferedImage.TYPE_INT_ARGB
		);
		
		Graphics2D g = out.createGraphics();
		g.setComposite(AlphaComposite.Src);
		g.drawImage(image, 0, 0, null);
		g.dispose();
		
		return out;
	}
}
