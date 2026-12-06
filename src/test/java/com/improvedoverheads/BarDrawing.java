package com.improvedoverheads;

import java.awt.Color;
import java.awt.Graphics2D;

final class BarDrawing
{
	private static final Color TRANSPARENT = new Color(0, 0, 0, 0);

	static void drawCustomBar(Graphics2D graphics, int x, int y, int width, int height, int fillWidth, Color frontColor,
			Color backColor, Color borderColor)
	{
		drawCustomBar(graphics, x, y, width, height, fillWidth, OverheadsHealthBarFillDirection.LEFT_TO_RIGHT,
				OverheadsHealthBarGradient.SOLID, frontColor, frontColor, OverheadsHealthBarGradient.SOLID, backColor,
				backColor, 1.0, borderColor, 1, 0);
	}

	static void drawCustomBar(Graphics2D graphics, double x, double y, double width, double height, double fillExtent,
			OverheadsHealthBarFillDirection fillDirection, OverheadsHealthBarGradient frontGradient, Color frontColor,
			Color frontSecondaryColor, OverheadsHealthBarGradient backGradient, Color backColor,
			Color backSecondaryColor, double healthFraction, Color borderColor, double borderThickness,
			double cornerRadius)
	{
		drawCustomBar(graphics, x, y, width, height, fillExtent, fillDirection, frontGradient, frontColor,
				frontSecondaryColor, backGradient, backColor, backSecondaryColor, healthFraction,
				OverheadsHealthBarGradientCoordinates.SEGMENT, OverheadsHealthBarGradientCoordinates.SEGMENT,
				fillExtent, TRANSPARENT, 0, 1, TRANSPARENT, 0.0, borderColor, borderThickness, cornerRadius);
	}

	static void drawCustomBar(Graphics2D graphics, double x, double y, double width, double height, double fillExtent,
			OverheadsHealthBarFillDirection fillDirection, OverheadsHealthBarGradient frontGradient, Color frontColor,
			Color frontSecondaryColor, OverheadsHealthBarGradient backGradient, Color backColor,
			Color backSecondaryColor, double healthFraction,
			OverheadsHealthBarGradientCoordinates frontGradientCoordinates,
			OverheadsHealthBarGradientCoordinates backGradientCoordinates, double damageTrailExtent,
			Color damageTrailColor, int segmentMaximumValue, int unitsPerSegment, Color segmentColor,
			double segmentThickness, Color borderColor, double borderThickness, double cornerRadius)
	{
		BarAppearance appearance = new BarAppearance();
		appearance.frontGradient = frontGradient;
		appearance.backGradient = backGradient;
		appearance.backColor = backColor;
		appearance.backSecondaryColor = backSecondaryColor;
		appearance.frontGradientCoordinates = frontGradientCoordinates;
		appearance.backGradientCoordinates = backGradientCoordinates;
		appearance.damageTrailColor = damageTrailColor;
		appearance.unitsPerSegment = unitsPerSegment;
		appearance.segmentColor = segmentColor;
		appearance.segmentThickness = segmentThickness;
		appearance.borderColor = borderColor;
		appearance.borderThickness = borderThickness;
		appearance.cornerRadius = cornerRadius;
		OverheadsHealthBarRenderer.drawCustomBar(graphics, new java.awt.geom.Rectangle2D.Double(x, y, width, height),
				fillExtent, fillDirection, frontColor, frontSecondaryColor, healthFraction, damageTrailExtent,
				segmentMaximumValue, appearance);
	}
}
