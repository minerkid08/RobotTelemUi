package com.minerkid08.telemetryui

interface UiInput
{
	fun update();
	fun getUp(): Boolean;
	fun getDown(): Boolean;
	fun getLeft(): Boolean;
	fun getRight(): Boolean;
}

interface UiOutput
{
	fun newFrame();
	fun addLine(line: String);
	fun endFrame();
	fun getWidth(): Int;
	fun getHeight(): Int;
}

abstract class UiElement(@JvmField val id: String)
{
	abstract fun render(renderer: Renderer, selected: Boolean);
	abstract fun update(input: UiInput, selected: Boolean): Boolean;
}

class ContainerState(val id: String)
{
	var opened = false;
}

class Ui(private val input: UiInput, private val output: UiOutput)
{
	private val containerStates = ArrayList<ContainerState>();
	private val renderer = Renderer(output);
	private val mainContainer = UiContainer(ContainerState(""), "", null);
	private var curContainer: UiContainer = mainContainer;

	init
	{
		mainContainer.open();
	}

	fun newFrame()
	{
		input.update();
		output.newFrame();
	}

	fun endFrame()
	{
		if (curContainer != mainContainer)
			error("did not call treePop() enough");
		if (input.getUp())
			mainContainer.scrollUp();
		if (input.getDown())
			mainContainer.scrollDown();
		mainContainer.clampSelected();
		mainContainer.render(renderer, true);
		renderer.endFrame();
	}

	fun button(label: String): Boolean
	{
		addItem<Button>(curContainer, label, { Button(label) });
		val i = curContainer.itemCount - 1;
		val items = curContainer.items;
		return items[i].update(input, curContainer.selectedIndex == i);
	}

	fun intInput(label: String, value: IntPtr, step: Int = 0): Boolean
	{
		addItem<IntInput>(curContainer, label, { IntInput(label, value, step) });
		val i = curContainer.itemCount - 1;
		val items = curContainer.items;
		(items[i] as IntInput).step = step;
		return items[i].update(input, curContainer.selectedIndex == i);
	}

	fun intInput(label: String, value: IntPtr, step: Int, min: Int, max: Int): Boolean
	{
		addItem<IntInput>(curContainer, label, { IntInput(label, value, step, min, max) });
		val i = curContainer.itemCount - 1;
		val items = curContainer.items;
		(items[i] as IntInput).step = step;
		(items[i] as IntInput).min = min;
		(items[i] as IntInput).max = max;
		return items[i].update(input, curContainer.selectedIndex == i);
	}

	fun floatInput(label: String, value: FloatPtr, step: Float = 0.5f): Boolean
	{
		addItem<FloatInput>(curContainer, label, { FloatInput(label, value, step) });
		val i = curContainer.itemCount - 1;
		val items = curContainer.items;
		(items[i] as FloatInput).step = step;
		return items[i].update(input, curContainer.selectedIndex == i);
	}

	fun floatInput(label: String, value: FloatPtr, step: Float, min: Float, max: Float): Boolean
	{
		addItem<FloatInput>(curContainer, label, { FloatInput(label, value, step, min, max) });
		val i = curContainer.itemCount - 1;
		val items = curContainer.items;
		(items[i] as FloatInput).step = step;
		(items[i] as FloatInput).min = min;
		(items[i] as FloatInput).max = max;
		return items[i].update(input, curContainer.selectedIndex == i);
	}

	fun checkbox(label: String, value: BoolPtr): Boolean
	{
		addItem<Checkbox>(curContainer, label, { Checkbox(label, value) });
		val i = curContainer.itemCount - 1;
		val items = curContainer.items;
		return items[i].update(input, curContainer.selectedIndex == i);
	}

	fun dropdown(label: String, value: IntPtr, items: Array<String>): Boolean
	{
		addItem<Dropdown>(
			curContainer,
			label,
			{ Dropdown(label, curContainer, value, items) });
		val i = curContainer.itemCount - 1;
		val items2 = curContainer.items;
		return items2[i].update(input, curContainer.selectedIndex == i);
	}

	fun treeNode(label: String, startOpen: Boolean = false): Boolean
	{
		val i = curContainer.itemCount;
		val items = curContainer.items;

		var shouldGenerate = false;

		if (items.size <= i)
			shouldGenerate = true;
		else if (items[i] !is UiContainer)
			shouldGenerate = true;
		else if (items[i].id != label)
			shouldGenerate = true;

		if (shouldGenerate)
		{
			var containerState = getContainerState(label, curContainer);
			if (containerState == null)
				containerState = addContainerState(label, curContainer);
			val item = UiContainer(containerState, label, curContainer);

			if (items.size <= i)
				items.add(item);
			else
				items[i] = item;

			if (startOpen)
				item.open();
		}

		curContainer.itemCount++;
		val open = items[i].update(input, curContainer.selectedIndex == i);
		if (open)
			curContainer = items[i] as UiContainer;
		return open;
	}

	fun treePop()
	{
		if (curContainer.parent == null)
			error("called treePop() too many times");
		curContainer = curContainer.parent!!;
	}

	fun <T : UiElement> custom(
		clazz: Class<T>,
		label: String,
		constructor: (String) -> T,
		update: (T) -> Unit
	): Boolean
	{
		val i = curContainer.itemCount;
		val items = curContainer.items;
		if (items.size <= i)
			items.add(constructor(label));
		else if (clazz.isInstance(items[i]))
			items[i] = constructor(label);
		else if (items[i].id != label)
			items[i] = constructor(label);
		else
			update(clazz.cast(items[i]));
		curContainer.itemCount++;
		return items[i].update(input, curContainer.selectedIndex == i);
	}

	fun <T : UiElement> custom(clazz: Class<T>, label: String, constructor: (String) -> T): Boolean
	{
		val i = curContainer.itemCount;
		val items = curContainer.items;
		if (items.size <= i)
			items.add(constructor(label));
		else if (clazz.isInstance(items[i]))
			items[i] = constructor(label);
		else if (items[i].id != label)
			items[i] = constructor(label);
		curContainer.itemCount++;
		return items[i].update(input, curContainer.selectedIndex == i);
	}

	fun text(label: String)
	{
		val count = curContainer.renderItemCount;
		val i = curContainer.itemCount - 1;
		val items = curContainer.renderItems;

		if (items.size <= count)
			items.add(RenderItem(i, RenderItemType.Text, label));
		else
		{
			items[count].after = i;
			items[count].type = RenderItemType.Text
			items[count].arg = label;
		}
		curContainer.renderItemCount++;
	}

	fun seperator()
	{
		val count = curContainer.renderItemCount;
		val i = curContainer.itemCount - 1;
		val items = curContainer.renderItems;

		if (items.size <= count)
			items.add(RenderItem(i, RenderItemType.Seperator, null));
		else
		{
			items[count].after = i;
			items[count].type = RenderItemType.Seperator;
			items[count].arg = null;
		}
		curContainer.renderItemCount++;
	}

	fun seperatorText(label: String)
	{
		val count = curContainer.renderItemCount;
		val i = curContainer.itemCount - 1;
		val items = curContainer.renderItems;

		if (items.size <= count)
			items.add(RenderItem(i, RenderItemType.Seperator, label));
		else
		{
			items[count].after = i;
			items[count].type = RenderItemType.Seperator;
			items[count].arg = label;
		}
		curContainer.renderItemCount++;
	}

	fun sameLine()
	{
		val count = curContainer.renderItemCount;
		val i = curContainer.itemCount - 1;
		val items = curContainer.renderItems;

		if (items.size <= count)
			items.add(RenderItem(i, RenderItemType.SameLine));
		else
		{
			items[count].after = i;
			items[count].type = RenderItemType.SameLine;
		}
		curContainer.renderItemCount++;
	}

	private inline fun <reified T : UiElement> addItem(
		container: UiContainer,
		id: String,
		constructor: () -> T
	)
	{
		val i = container.itemCount;
		val items = container.items;
		if (items.size <= i)
			items.add(constructor());
		else if (items[i] !is T)
			items[i] = constructor();
		else if (items[i].id != id)
			items[i] = constructor();
		container.itemCount++;
	}

	fun getContainerState(containerId: String, container: UiContainer): ContainerState?
	{
		var id = container.id;
		var c: UiContainer? = container.parent;
		while (c != null)
		{
			id = "${c.parent}.$id";
			c = c.parent;
		}

		id = "$id.$containerId";

		for (state in containerStates)
		{
			if (state.id == id)
				return state;
		}

		return null;
	}

	fun addContainerState(containerId: String, container: UiContainer): ContainerState
	{
		var id = container.id;
		var c: UiContainer? = container.parent;
		while (c != null)
		{
			id = "${c.parent}.$id";
			c = c.parent;
		}

		id = "$id.$containerId";

		val state = ContainerState(id);
		containerStates.add(state);
		return state;
	}
}