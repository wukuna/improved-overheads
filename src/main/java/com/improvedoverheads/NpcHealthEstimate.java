package com.improvedoverheads;

final class NpcHealthEstimate
{
	private int npcId;
	private int lastTick;
	private int maximum;
	private int scale;
	private int low;
	private int high;
	private int pendingChange;

	void record(int id, int tick, int change)
	{
		advance(id, tick);
		pendingChange += change;
	}

	int current(int id, int tick, int ratio, int barScale, int maxHp)
	{
		advance(id, tick);
		int change = pendingChange;
		pendingChange = 0;

		int min = 1;
		int max = maxHp;
		if (ratio == 0)
		{
			min = max = 0;
		}
		else if (barScale > 1)
		{
			int steps = barScale - 1;
			min = Math.max(1, (int) (((long) maxHp * (ratio - 1) + steps - 1) / steps));
			max = (int) Math.min(maxHp, ((long) maxHp * ratio - 1) / steps);
		}

		if (min > max)
		{
			maximum = 0;
			return -1;
		}

		if (maximum == maxHp && scale == barScale)
		{
			int predictedLow = Math.min(maxHp, low + change);
			int predictedHigh = Math.min(maxHp, high + change);
			if (predictedLow <= max && predictedHigh >= min)
			{
				min = Math.max(min, predictedLow);
				max = Math.min(max, predictedHigh);
			}
		}
		else if (maximum == 0 && change < 0 && barScale > 1 && maxHp + change >= min && maxHp + change <= max)
		{
			min = max = maxHp + change;
		}

		maximum = maxHp;
		scale = barScale;
		low = min;
		high = max;
		return low + (high - low + 1) / 2;
	}

	private void advance(int id, int tick)
	{
		if (id != npcId || tick < lastTick || tick - lastTick > 1)
		{
			maximum = 0;
			pendingChange = 0;
		}
		npcId = id;
		lastTick = tick;
	}
}
