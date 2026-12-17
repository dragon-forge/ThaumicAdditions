
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.SplittableRandom;

public class NebulaGenerator
{
	public static void main(String[] args) throws Exception
	{
		int width = args.length > 0 ? Integer.parseInt(args[0]) : 64;
		int height = args.length > 1 ? Integer.parseInt(args[1]) : width;
		File outputDir = new File("runs/texproc/nebula");
		outputDir.mkdirs();
		for(int i = 0; i < 32; i++)
		{
			File output = new File(outputDir, "nebula_" + i + ".png");
			long seed = args.length > 3 ? Long.parseLong(args[3]) : System.nanoTime();

//		seed = 3168502175400L;
			
			BufferedImage image = generate(width, height, seed);
			
			ImageIO.write(image, "png", output);
			System.out.println("Generated: " + output.getAbsolutePath());
			System.out.println("Seed: " + seed);
		}
	}
	
	public static BufferedImage generate(int width, int height, long seed)
	{
		BufferedImage image = new BufferedImage(
				width, height, BufferedImage.TYPE_INT_RGB
		);
		
		for(int y = 0; y < height; y++)
		{
			double v = (double) y / height;
			
			for(int x = 0; x < width; x++)
			{
				double u = (double) x / width;
				
				// Large, slowly changing nebula structures.
				double blue = fbm(u, v, 3, 3, 5, seed);
				double teal = fbm(u, v, 2, 2, 5, seed + 100);
				double purple = fbm(u, v, 3, 2, 5, seed + 200);
				
				// Smaller detail variations.
				double detail = fbm(u, v, 12, 12, 4, seed + 300);
				
				// Convert noise into soft cloud masks.
				double b = smoothstep(0.43, 0.73, blue);
				double t = smoothstep(0.49, 0.76, teal);
				double p = smoothstep(0.47, 0.75, purple);
				
				double variation = 0.65 + detail * 0.7;
				
				// Dark space background.
				double r = 2;
				double g = 3;
				double bl = 13;
				
				// Blue nebula.
				r += b * 5 * variation;
				g += b * 27 * variation;
				bl += b * 85 * variation;
				
				// Cyan / teal nebula.
				r += t * 2 * variation;
				g += t * 29 * variation;
				bl += t * 37 * variation;
				
				// Purple nebula.
				r += p * 39 * variation;
				g += p * 2 * variation;
				bl += p * 45 * variation;
				
				// Additional deep-blue atmospheric glow.
				double glow = smoothstep(0.35, 0.7, blue * 0.65 + teal * 0.35);
				bl += glow * 15;
				
				int rgb =
						(clamp(r) << 16) |
								(clamp(g) << 8) |
								clamp(bl);
				
				image.setRGB(x, y, rgb);
			}
		}
		
		addStars(image, seed);
		return image;
	}
	
	// ------------------------------------------------------------
	// Periodic value noise
	// ------------------------------------------------------------
	
	private static double fbm(
			double x, double y,
			int gridX, int gridY,
			int octaves, long seed)
	{
		double value = 0;
		double amplitude = 1;
		double totalAmplitude = 0;
		
		for(int i = 0; i < octaves; i++)
		{
			value += valueNoise(
					x, y, gridX, gridY, seed + i * 7919L
			) * amplitude;
			
			totalAmplitude += amplitude;
			amplitude *= 0.5;
			
			gridX *= 2;
			gridY *= 2;
		}
		
		return value / totalAmplitude;
	}
	
	private static double valueNoise(
			double x, double y,
			int gridX, int gridY,
			long seed)
	{
		double px = x * gridX;
		double py = y * gridY;
		
		int ix = (int) Math.floor(px);
		int iy = (int) Math.floor(py);
		
		double fx = px - ix;
		double fy = py - iy;
		
		// Smooth interpolation.
		fx = fade(fx);
		fy = fade(fy);
		
		int x0 = Math.floorMod(ix, gridX);
		int y0 = Math.floorMod(iy, gridY);
		int x1 = (x0 + 1) % gridX;
		int y1 = (y0 + 1) % gridY;
		
		double a = hash(x0, y0, seed);
		double b = hash(x1, y0, seed);
		double c = hash(x0, y1, seed);
		double d = hash(x1, y1, seed);
		
		double top = lerp(a, b, fx);
		double bottom = lerp(c, d, fx);
		
		return lerp(top, bottom, fy);
	}
	
	private static double hash(int x, int y, long seed)
	{
		long n = seed;
		n ^= (long) x * 0x9E3779B97F4A7C15L;
		n ^= (long) y * 0xC2B2AE3D27D4EB4FL;
		
		n ^= n >>> 30;
		n *= 0xBF58476D1CE4E5B9L;
		n ^= n >>> 27;
		n *= 0x94D049BB133111EBL;
		n ^= n >>> 31;
		
		return (n >>> 11) * 0x1.0p-53;
	}
	
	private static double fade(double t)
	{
		return t * t * t * (t * (t * 6 - 15) + 10);
	}
	
	private static double lerp(double a, double b, double t)
	{
		return a + (b - a) * t;
	}
	
	private static double smoothstep(double min, double max, double value)
	{
		double t = Math.max(0, Math.min(1, (value - min) / (max - min)));
		return t * t * (3 - 2 * t);
	}
	
	private static int clamp(double value)
	{
		return (int) Math.max(0, Math.min(255, value));
	}
	
	// ------------------------------------------------------------
	// Stars
	// ------------------------------------------------------------
	
	private static void addStars(BufferedImage image, long seed)
	{
		int width = image.getWidth();
		int height = image.getHeight();
		
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(
				RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON
		);
		
		SplittableRandom random = new SplittableRandom(seed ^ 0xABCDEF);
		
		int count = width * height / 5000;
		
		for(int i = 0; i < count; i++)
		{
			double x = random.nextDouble(width);
			double y = random.nextDouble(height);
			
			double radius = 1.0 + random.nextDouble(3.5);
			float brightness = (float) (0.3 + random.nextDouble(0.7));
			
			int alpha = (int) (brightness * 110);
			
			// Draw wrapped copies to preserve seamless tiling.
			for(int ox = -1; ox <= 1; ox++)
			{
				for(int oy = -1; oy <= 1; oy++)
				{
					double sx = x + ox * width;
					double sy = y + oy * height;
					
					drawGlow(g, sx, sy, radius, alpha);
					
					// Bright star core.
					g.setColor(new Color(
							200, 205, 255,
							Math.min(255, (int) (brightness * 220))
					));
					
					double core = 0.5 + brightness * 0.6;
					
					g.fill(new Ellipse2D.Double(
							sx - core / 2,
							sy - core / 2,
							core, core
					));
				}
			}
		}
		
		g.dispose();
	}
	
	private static void drawGlow(
			Graphics2D g,
			double x, double y,
			double radius, int alpha)
	{
		float[] fractions = {0.0F, 0.25F, 1.0F};
		
		Color[] colors = {
				new Color(190, 205, 255, alpha),
				new Color(130, 160, 255, alpha / 3),
				new Color(80, 100, 255, 0)
		};
		
		g.setPaint(new RadialGradientPaint(
				(float) x, (float) y,
				(float) radius * 2,
				fractions, colors
		));
		
		double size = radius * 4;
		
		g.fill(new Ellipse2D.Double(
				x - size / 2,
				y - size / 2,
				size, size
		));
	}
}
