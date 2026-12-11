package com.minerkid08.telemetryui

open class UiContainer(val state: ContainerState, id: String, val parent: UiContainer?): UiElement(id)
{
	var selectedIndex = -1;
	protected var selectedId: String? = null;
	var itemCount = 0;
	val items = ArrayList<UiElement>();

	val renderItems = ArrayList<RenderItem>();
	var renderItemCount = 0;

	override fun render(renderer: Renderer, selected: Boolean)
	{
		val s = if(state.opened) "V" else ">";
		renderer.addLine("$s $id", selected && selectedIndex == -1);
		if(state.opened)
		{
			if(selectedIndex > -1 && items[selectedIndex].id != selectedId)
			{
				for(i in 0 until itemCount)
				{
					val item = items[i];
					if(item.id == selectedId)
					{
						selectedIndex = i;
						break;
					}
				}
				clampSelected();
			}
			var renderItemInd = 0;
			renderer.addIndent();

			while(renderItemInd < renderItemCount && renderItems[renderItemInd].after == -1)
			{
				val item = renderItems[renderItemInd];
				when(item.type)
				{
					RenderItemType.Text      ->
						renderer.addLine(item.arg!!, false);
					RenderItemType.Seperator ->
						renderer.seperator(item.arg);
					RenderItemType.SameLine  ->
						renderer.sameLine();
				}
				renderItemInd++;
			}

			for(i in 0 until itemCount)
			{
				while(renderItemInd < renderItemCount && renderItems[renderItemInd].after < i)
					renderItemInd++;
				val elem = items[i];
				elem.render(renderer, i == selectedIndex && selected);
				while(renderItemInd < renderItemCount && renderItems[renderItemInd].after == i)
				{
					val item = renderItems[renderItemInd];
					when(item.type)
					{
						RenderItemType.Text      ->
							renderer.addLine(item.arg!!, false);
						RenderItemType.Seperator ->
							renderer.seperator(item.arg);
						RenderItemType.SameLine  ->
							renderer.sameLine();
					}
					renderItemInd++;
				}
			}
			renderer.removeIndent();
			itemCount = 0;
			renderItemCount = 0;
		}
	}

	override fun update(input: UiInput, selected: Boolean): Boolean
	{
		if(selectedIndex == -1 && selected)
		{
			if(input.getRight())
			{
				selectedIndex = -1;
				state.opened = !state.opened;
			}
		}

		return state.opened;
	}

	open fun scrollUp(): Boolean
	{
		if(!state.opened) return false;
		if(selectedIndex >= 0)
		{
			val item = items[selectedIndex];
			if(item is UiContainer)
			{
				if(item.scrollUp())
					return true;
			}
		}
		if(selectedIndex == -1)
			return false;
		selectedIndex--;
		if(selectedIndex != -1)
			selectedId = items[selectedIndex].id;
		return true;
	}

	open fun scrollDown(): Boolean
	{
		if(!state.opened) return false;
		if(selectedIndex >= 0)
		{
			val item = items[selectedIndex];
			if(item is UiContainer)
			{
				if(item.scrollDown())
					return true;
			}
		}
		if(selectedIndex == itemCount - 1)
			return false;
		selectedIndex++;
		selectedId = items[selectedIndex].id;
		return true;
	}

	fun clampSelected()
	{
		if(id == "" && selectedIndex < 0)
			selectedIndex = 0;
		if(selectedIndex < -1)
			selectedIndex = -1;
		if(selectedIndex >= itemCount)
			selectedIndex = itemCount - 1;
	}

	fun open()
	{
		selectedIndex = -1;
		state.opened = true;
	}

	fun close()
	{
		selectedIndex = -1;
		state.opened = false;
	}
}
