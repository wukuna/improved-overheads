package com.improvedoverheads;

final class NpcHealthEstimate
{
	private int npcId;
	private int lastTick;
	private int maximum;
	private int scale;
	private int low;
	private int high;
	private int displayed;
	private int lastRatio;
	private int pendingChange;
	private int changeTick;

	void exact(int id, int tick, int ratio, int barScale, int maxHp, int hp)
	{
		advance(id, tick);
		maximum = maxHp;
		scale = barScale;
		lastRatio = ratio;
		displayed = low = high = hp;
		pendingChange = 0;
	}

	void record(int id, int tick, int change)
	{
		advance(id, tick);
		pendingChange += change;
		changeTick = tick;
	}

	int current(int id, int tick, int ratio, int barScale, int maxHp)
	{
		advance(id, tick);
		int change = tick - changeTick <= 1 ? pendingChange : 0;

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
			pendingChange = 0;
			return -1;
		}

		int next = min + (max - min + 1) / 2;
		if (maximum == maxHp && scale == barScale)
		{
			int predictedLow = Math.min(maxHp, low + change);
			int predictedHigh = Math.min(maxHp, high + change);
			if (predictedLow <= max && predictedHigh >= min)
			{
				min = Math.max(min, predictedLow);
				max = Math.min(max, predictedHigh);
				next = Math.max(min, Math.min(max, displayed + change));
			}
			else if (ratio == lastRatio && change != 0)
			{
				if (tick > changeTick)
					pendingChange = 0;
				return displayed;
			}
			else if (ratio == lastRatio + 1 && lastRatio > 0 && change == 0)
			{
				next = min;
			}
		}
		else if (maximum == 0 && change < 0 && barScale > 1 && maxHp + change >= min && maxHp + change <= max)
		{
			next = min = max = maxHp + change;
		}

		maximum = maxHp;
		scale = barScale;
		low = min;
		high = max;
		lastRatio = ratio;
		pendingChange = 0;
		displayed = next;
		return displayed;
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
