package com.minerkid08.telemetryui

class Button(id: String) : UiElement(id)
{
	override fun render(renderer: Renderer, selected: Boolean)
	{
		renderer.addLine(id, selected);
	}

	override fun update(input: UiInput, selected: Boolean): Boolean
	{
		return selected && input.getRight();
	}
}

class IntInput(
	id: String,
	private val value: IntPtr,
	var step: Int,
	var min: Int = Int.MIN_VALUE,
	var max: Int = Int.MAX_VALUE
) : UiElement(id)
{
	override fun render(renderer: Renderer, selected: Boolean)
	{
		renderer.addLine("$id: ${value.value}", selected);
	}

	override fun update(input: UiInput, selected: Boolean): Boolean
	{
		if (!selected) return false;
		if (input.getRight())
		{
			if (value.value < max)
			{
				value.value += step;
				return true;
			}
		}
		if (input.getLeft())
		{
			if (value.value > min)
			{
				value.value -= step;
				return true;
			}
		}
		return false;
	}
}

class FloatInput(
	id: String,
	private val value: FloatPtr,
	var step: Float,
	var min: Float = Float.NEGATIVE_INFINITY,
	var max: Float = Float.POSITIVE_INFINITY
) : UiElement(id)
{
	override fun render(renderer: Renderer, selected: Boolean)
	{
		renderer.addLine("$id: ${value.value}", selected);
	}

	override fun update(input: UiInput, selected: Boolean): Boolean
	{
		if (!selected) return false;
		if (input.getRight())
		{
			if (value.value < max)
			{
				value.value += step;
				return true;
			}
		}
		if (input.getLeft())
		{
			if (value.value > min)
			{
				value.value -= step;
				return true;
			}
		}
		return false;
	}
}

class Checkbox(id: String, private val value: BoolPtr) : UiElement(id)
{
	override fun render(renderer: Renderer, selected: Boolean)
	{
		renderer.addLine("$id: ${if (value.value) "[V]" else "[X]"}", selected);
	}

	override fun update(input: UiInput, selected: Boolean): Boolean
	{
		if (!selected) return false;
		if (input.getRight())
		{
			value.value = !value.value;
			return true;
		}
		return false;
	}
}

class Dropdown(
	id: String, parent: UiContainer, private val value: IntPtr, private val listItems: Array<String>
) : UiContainer(ContainerState(""), id, parent)
{
	init
	{
		for (item in listItems) items.add(Button(item));
	}

	override fun render(renderer: Renderer, selected: Boolean)
	{
		renderer.addLine("$id: ${listItems[value.value]}", selected && selectedIndex == -1);
		if (state.opened)
		{
			renderer.addIndent();
			for ((i, elem) in items.withIndex()) elem.render(renderer, i == selectedIndex && selected);
			renderer.removeIndent();
		}
	}

	override fun update(input: UiInput, selected: Boolean): Boolean
	{
		if (selectedIndex == -1 && selected)
		{
			if (input.getRight())
			{
				selectedIndex = -1;
				state.opened = !state.opened;
			}
			return false;
		}
		for ((i, item) in items.withIndex())
		{
			if (item.update(input, selectedIndex == i))
			{
				value.value = i;
				close();
				return true;
			}
		}

		return false;
	}

	override fun scrollUp(): Boolean
	{
		if (!state.opened) return false;
		if (selectedIndex == -1) return false;
		selectedIndex--;
		return true;
	}

	override fun scrollDown(): Boolean
	{
		if (!state.opened) return false;
		if (selectedIndex == items.size - 1) return false;
		selectedIndex++;
		return true;
	}
}