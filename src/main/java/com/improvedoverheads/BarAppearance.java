package com.improvedoverheads;

import java.awt.Color;

final class BarAppearance
{
	OverheadsHealthBarGradient frontGradient = OverheadsHealthBarGradient.SOLID;
	OverheadsHealthBarGradient backGradient = OverheadsHealthBarGradient.SOLID;
	Color backColor;
	Color backSecondaryColor;
	OverheadsHealthBarGradientCoordinates frontGradientCoordinates = OverheadsHealthBarGradientCoordinates.SEGMENT;
	OverheadsHealthBarGradientCoordinates backGradientCoordinates = OverheadsHealthBarGradientCoordinates.SEGMENT;
	Color damageTrailColor = new Color(0, 0, 0, 0);
	int unitsPerSegment = 1;
	Color segmentColor = new Color(0, 0, 0, 0);
	double segmentThickness;
	Color borderColor;
	double borderThickness;
	double cornerRadius;

	void solid(Color background, Color border, double thickness, double radius)
	{
		backColor = background;
		backSecondaryColor = background;
		borderColor = border;
		borderThickness = thickness;
		cornerRadius = radius;
	}

	void read(OverheadsConfig config, boolean prayer, boolean segmented)
	{
		frontGradient = prayer ? OverheadsHealthBarGradient.SOLID : config.healthBarFrontGradient();
		backGradient = prayer ? OverheadsHealthBarGradient.SOLID : config.healthBarBackGradient();
		backColor = prayer ? config.prayerBackColor() : config.healthBarBackColor();
		backSecondaryColor = prayer ? config.prayerBackColor() : config.healthBarBackSecondaryColor();
		frontGradientCoordinates = config.healthBarFrontGradientCoordinates();
		backGradientCoordinates = config.healthBarBackGradientCoordinates();
		damageTrailColor = config.healthBarDamageTrailColor();
		unitsPerSegment = config.healthBarHitpointsPerSegment();
		segmentColor = config.healthBarSegmentColor();
		segmentThickness = segmented ? config.healthBarSegmentThickness() : 0;
		borderColor = prayer ? config.prayerBorderColor() : config.healthBarBorderColor();
		borderThickness = prayer ? config.prayerBorderThickness() : config.healthBarBorderThickness();
		cornerRadius = prayer ? config.prayerCornerRadius() : config.healthBarCornerRadius();
	}
}
